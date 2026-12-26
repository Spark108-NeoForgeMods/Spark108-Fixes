package ru.spark108.fixes.compat;

import org.objectweb.asm.Opcodes;
import org.objectweb.asm.commons.ClassRemapper;
import org.objectweb.asm.commons.Remapper;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.FieldInsnNode;
import org.objectweb.asm.tree.InsnList;
import org.objectweb.asm.tree.InsnNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;

/** Адаптирует байткод Advanced Solar Panels и Gravitation Suite к API IC2. */
public final class Ic2AddonRemapper {
    private static final String ORIGINAL_PACKAGE = "me/halfcooler/ic2r/";
    private static final String EDIT_TAG_ARGS = "Lnet/minecraft/world/item/ItemStack;Ljava/util/function/Consumer;";
    private static final String COMPONENT = "Lnet/minecraft/core/component/DataComponentType;";
    private static final String HOLDER = "net/neoforged/neoforge/registries/DeferredHolder";

    private static final Remapper NAMES = new Remapper(Opcodes.ASM9) {
        @Override
        public String map(String name) {
            if (!name.startsWith(ORIGINAL_PACKAGE)) {
                return name;
            }
            return "ic2/" + name.substring(ORIGINAL_PACKAGE.length())
                    .replace("IC2R", "IC2").replace("Ic2r", "Ic2");
        }

        @Override
        public Object mapValue(Object value) {
            if (value instanceof String text) {
                return text.replace("ic2r", "ic2").replace("IC2R", "IC2");
            }
            return super.mapValue(value);
        }
    };

    private Ic2AddonRemapper() {
    }

    public static void remap(ClassNode node) {
        if (!node.name.startsWith("com/ziqi/advancedsolar/") && !node.name.startsWith("com/ziqi/gravitation_suite/")) {
            return;
        }

        // ClassRemapper учитывает также сигнатуры, кадры стека и ссылки внутри лямбд.
        ClassNode mapped = new ClassNode();
        node.accept(new ClassRemapper(mapped, NAMES));
        for (MethodNode method : mapped.methods) {
            adaptCalls(method);
        }

        node.superName = mapped.superName;
        node.interfaces = mapped.interfaces;
        node.signature = mapped.signature;
        node.innerClasses = mapped.innerClasses;
        node.fields = mapped.fields;
        node.methods = mapped.methods;
    }

    private static void adaptCalls(MethodNode method) {
        for (AbstractInsnNode insn : method.instructions.toArray()) {
            if (insn instanceof MethodInsnNode call && call.getOpcode() == Opcodes.INVOKESTATIC
                    && call.owner.equals("ic2/core/util/StackUtil") && call.name.equals("editTag")
                    && call.desc.equals("(" + EDIT_TAG_ARGS + ")V")) {
                // На стеке уже лежат ItemStack и Consumer. Ставим CUSTOM_DATA перед ними.
                InsnList prefix = new InsnList();
                prefix.add(new FieldInsnNode(Opcodes.GETSTATIC, "net/minecraft/core/component/DataComponents",
                        "CUSTOM_DATA", COMPONENT));
                prefix.add(new InsnNode(Opcodes.DUP_X2));
                prefix.add(new InsnNode(Opcodes.POP));
                method.instructions.insertBefore(call, prefix);
                call.owner = "net/minecraft/world/item/component/CustomData";
                call.name = "update";
                call.desc = "(" + COMPONENT + EDIT_TAG_ARGS + ")V";
                method.maxStack = Math.max(4, method.maxStack);
            } else if (insn instanceof FieldInsnNode field && field.getOpcode() == Opcodes.GETSTATIC
                    && field.owner.equals("ic2/core/ref/Ic2Blocks") && field.name.equals("RUBBER_LOG")
                    && field.desc.equals("L" + HOLDER + ";")
                    && field.getNext() instanceof MethodInsnNode get && get.getOpcode() == Opcodes.INVOKEVIRTUAL
                    && get.owner.equals(HOLDER) && get.name.equals("get") && get.desc.equals("()Ljava/lang/Object;")) {
                // В IC2 это непосредственно экземпляр блока.
                field.desc = "Lic2/core/block/misc/RubberLogBlock;";
                method.instructions.remove(get);
            }
        }
    }
}

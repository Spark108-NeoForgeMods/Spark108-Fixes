package ru.spark108.fixes;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

/** Исправляет только ссылки на тип рецепта и предметы, не меняя произвольный текст. */
public final class RecipeIds {
    private RecipeIds() {}

    public static boolean supports(String namespace, String version) {
        return switch (namespace) {
            case "advanced_solar_panels" -> "1.1.9-1.21.1".equals(version);
            case "gravitation_suite" -> "1.0.5-1.21.1".equals(version);
            default -> false;
        };
    }

    public static void adapt(JsonElement json) {
        if (json.isJsonArray()) {
            json.getAsJsonArray().forEach(RecipeIds::adapt);
        } else if (json.isJsonObject()) {
            JsonObject object = json.getAsJsonObject();
            for (var field : object.entrySet()) {
                var value = field.getValue();
                if (value.isJsonObject() || value.isJsonArray()) {
                    adapt(value);
                } else if ((field.getKey().equals("item") || field.getKey().equals("type"))
                        && value.isJsonPrimitive() && value.getAsJsonPrimitive().isString()) {
                    String id = value.getAsString();
                    if (id.startsWith("ic2r:")) {
                        object.addProperty(field.getKey(), "ic2:" + id.substring(5));
                    }
                }
            }
        }
    }
}

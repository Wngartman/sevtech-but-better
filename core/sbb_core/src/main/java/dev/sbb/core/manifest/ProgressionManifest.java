package dev.sbb.core.manifest;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import dev.sbb.core.state.CivilizationStage;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class ProgressionManifest {
    public static final int CURRENT_SCHEMA_VERSION = 1;

    private final int schemaVersion;
    private final PolicyMode unclassifiedFallback;
    private final Set<String> classifiedNamespaces;
    private final Set<String> futureNamespaces;
    private final Map<String, ResourceRule> rules;

    public ProgressionManifest(int schemaVersion, PolicyMode unclassifiedFallback,
                               Set<String> classifiedNamespaces, Set<String> futureNamespaces,
                               Map<String, ResourceRule> rules) {
        this.schemaVersion = schemaVersion;
        this.unclassifiedFallback = unclassifiedFallback;
        this.classifiedNamespaces = Set.copyOf(classifiedNamespaces);
        this.futureNamespaces = Set.copyOf(futureNamespaces);
        this.rules = Collections.unmodifiableMap(new LinkedHashMap<>(rules));
    }

    public int schemaVersion() { return schemaVersion; }
    public PolicyMode unclassifiedFallback() { return unclassifiedFallback; }
    public Set<String> classifiedNamespaces() { return classifiedNamespaces; }
    public Set<String> futureNamespaces() { return futureNamespaces; }
    public Map<String, ResourceRule> rules() { return rules; }

    public static ProgressionManifest parse(String json) {
        JsonElement parsed = JsonParser.parseString(json);
        if (!parsed.isJsonObject()) throw new IllegalArgumentException("manifest root must be an object");
        JsonObject root = parsed.getAsJsonObject();
        int version = requiredInt(root, "schema_version");
        if (version != CURRENT_SCHEMA_VERSION) {
            throw new IllegalArgumentException("unsupported progression schema " + version + ", expected " + CURRENT_SCHEMA_VERSION);
        }
        PolicyMode fallback = PolicyMode.parse(requiredString(root, "unclassified_fallback"), null);
        if (fallback == null) throw new IllegalArgumentException("invalid unclassified_fallback");
        Set<String> classified = stringSet(root.getAsJsonArray("classified_namespaces"), "classified_namespaces");
        Set<String> future = stringSet(root.getAsJsonArray("future_namespaces"), "future_namespaces");
        Map<String, ResourceRule> resources = new LinkedHashMap<>();
        JsonArray rules = requiredArray(root, "resources");
        for (JsonElement element : rules) {
            if (!element.isJsonObject()) throw new IllegalArgumentException("resource entry must be an object");
            JsonObject object = element.getAsJsonObject();
            String id = requiredString(object, "id");
            ResourceRule rule = new ResourceRule(
                    id,
                    requiredStage(object, "reveal_stage"),
                    requiredStage(object, "obtain_stage"),
                    requiredStage(object, "use_stage"),
                    requiredStage(object, "automation_stage"),
                    requiredPolicy(object, "loot_policy"),
                    requiredPolicy(object, "trade_policy"),
                    requiredPolicy(object, "multiplayer_transfer_policy"),
                    requiredPolicy(object, "information_policy")
            );
            if (resources.put(id, rule) != null) throw new IllegalArgumentException("duplicate resource rule: " + id);
        }
        return new ProgressionManifest(version, fallback, classified, future, resources);
    }

    public List<String> validate() {
        List<String> errors = new ArrayList<>();
        if (!classifiedNamespaces.contains("minecraft")) errors.add("classification boundary must explicitly include minecraft");
        if (!classifiedNamespaces.contains("sbb_core")) errors.add("classification boundary must explicitly include sbb_core");
        for (ResourceRule rule : rules.values()) {
            if (rule.obtainStage().order() < rule.revealStage().order()) {
                errors.add(rule.resource() + " obtain_stage precedes reveal_stage");
            }
            if (rule.useStage().order() < rule.revealStage().order()) {
                errors.add(rule.resource() + " use_stage precedes reveal_stage");
            }
            if (rule.automationStage().order() < rule.useStage().order()) {
                errors.add(rule.resource() + " automation_stage precedes use_stage");
            }
        }
        return errors;
    }

    public Classification classify(String resourceId) {
        ResourceRule explicit = rules.get(resourceId);
        if (explicit != null) return new Classification(ClassificationKind.EXPLICIT_RULE, explicit);
        int separator = resourceId.indexOf(':');
        String namespace = separator > 0 ? resourceId.substring(0, separator) : "";
        if (futureNamespaces.contains(namespace)) return new Classification(ClassificationKind.FUTURE_NAMESPACE_DENY, null);
        if (classifiedNamespaces.contains(namespace)) return new Classification(ClassificationKind.CLASSIFIED_NAMESPACE_UNLISTED, null);
        return new Classification(ClassificationKind.OUTSIDE_BOUNDARY_REPORT, null);
    }

    public static ProgressionManifest safeDefault() {
        return new ProgressionManifest(CURRENT_SCHEMA_VERSION, PolicyMode.REPORT_ONLY,
                Set.of("minecraft", "sbb_core"), Set.of("create"), Map.of());
    }

    private static String requiredString(JsonObject object, String key) {
        JsonElement element = object.get(key);
        if (element == null || !element.isJsonPrimitive() || !element.getAsJsonPrimitive().isString()) {
            throw new IllegalArgumentException("missing string field " + key);
        }
        return element.getAsString();
    }

    private static int requiredInt(JsonObject object, String key) {
        JsonElement element = object.get(key);
        if (element == null || !element.isJsonPrimitive() || !element.getAsJsonPrimitive().isNumber()) {
            throw new IllegalArgumentException("missing integer field " + key);
        }
        return element.getAsInt();
    }

    private static JsonArray requiredArray(JsonObject object, String key) {
        JsonElement element = object.get(key);
        if (element == null || !element.isJsonArray()) throw new IllegalArgumentException("missing array field " + key);
        return element.getAsJsonArray();
    }

    private static Set<String> stringSet(JsonArray array, String key) {
        if (array == null) throw new IllegalArgumentException("missing array field " + key);
        Set<String> values = new LinkedHashSet<>();
        for (JsonElement element : array) {
            if (!element.isJsonPrimitive() || !element.getAsJsonPrimitive().isString()) {
                throw new IllegalArgumentException(key + " must contain only strings");
            }
            values.add(element.getAsString());
        }
        return values;
    }

    private static CivilizationStage requiredStage(JsonObject object, String key) {
        String value = requiredString(object, key);
        return CivilizationStage.parse(value).orElseThrow(() -> new IllegalArgumentException("invalid " + key + ": " + value));
    }

    private static PolicyMode requiredPolicy(JsonObject object, String key) {
        String value = requiredString(object, key);
        PolicyMode parsed = PolicyMode.parse(value, null);
        if (parsed == null) throw new IllegalArgumentException("invalid " + key + ": " + value);
        return parsed;
    }

    public enum ClassificationKind {
        EXPLICIT_RULE,
        FUTURE_NAMESPACE_DENY,
        CLASSIFIED_NAMESPACE_UNLISTED,
        OUTSIDE_BOUNDARY_REPORT
    }

    public record Classification(ClassificationKind kind, ResourceRule rule) {}
}

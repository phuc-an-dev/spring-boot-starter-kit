# Coding Conventions

## 1. Looping

- Only use traditional `for` loops or enhanced `for-each` loops.
- **Forbidden:** Do not use `.forEach()` method on collections or streams.

**Good:**

```java
for (int i = 0; i < userIdList.size(); i++) {
    String id = userIdList.get(i);
}

for (String id : userIdList) {
    // logic
}
```

**Bad:**

```java
userIdList.forEach(id -> { // logic });
```

## 2. Naming Collections

All collection variables must have a suffix indicating their type. Plural names (e.g., `ids`) are strictly forbidden.

- **List:** Use `...List` suffix. (e.g., `employeeList`, `regionIdList`)
- **Set:** Use `...Set` suffix. (e.g., `permissionSet`, `uniqueNameSet`)
- **Map:** Use `...Map` suffix. (e.g., `idToRegionMap`, `configMap`)

## 3. Meaningful Names

- Variable and method names must be descriptive and clear.
- Avoid cryptic abbreviations.
- Ensure the name reflects the actual content or purpose of the variable.

## 4. Configuration Management

- **Forbidden:** Do not use `@Value("${...}")` annotation to inject properties.
- **Forbidden:** Do not use Java `record`.
- **Required:** Use `@ConfigurationProperties(prefix = "...")` for mapping configuration properties to structured POJO
  classes.
- **Required:** Use standard classes with Lombok annotations (`@Getter`, `@Setter`, `@FieldDefaults`) instead.
- **Location:** Place all configuration property classes in the `global.properties` package.
- **Benefits:** Type safety, grouping related properties, and better validation support.

**Good:**

```java
@Getter
@Setter
@ConfigurationProperties(prefix = "app.security")
@FieldDefaults(level = AccessLevel.PRIVATE)
public class SecurityProperties {
    String secretKey;
    long tokenExpiration;
}
```

**Bad:**

```java
public record SecurityProperties(String secretKey, long tokenExpiration) {}
```

## 5. Avoid Deeply Nested Generics

- **Forbidden:** Do not use deeply nested generics like `Map<String, List<T>>` or `List<Map<String, Object>>` in method
  signatures or variable declarations.
- **Forbidden:** Do not use Java `record`.
- **Required:** Encapsulate the nested structure into a dedicated Lombok-annotated class.
- **Goal:** Improve readability and make the code's intent clearer.

**Good:**

```java
@Data
@AllArgsConstructor(staticName = "of")
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class SubRegionGroup {
    List<SubRegionResponse> subRegionList;
}
// Then use:
Map<String, SubRegionGroup> subRegionGroupMap = ...
```

**Bad:**
```java
Map<String, List<SubRegionResponse>> subRegionListByRegionIdMap = ...
```

## 6. Post-Processing Requirement
- **Mandatory:** After any code modification, the following steps MUST be executed in order:
    1. Run `python3 cleanup.py` to remove all blank lines.
    2. Run `./mvnw spotless:apply` to ensure 4-space indentation (IntelliJ style) and clean imports.
- **Goal:** Ensure every commit is perfectly formatted and strictly follows the "No Blank Lines" policy.


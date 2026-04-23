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
- **Required:** Use `@ConfigurationProperties(prefix = "...")` for mapping configuration properties to structured POJO classes.
- **Location:** Place all configuration property classes in the `global.properties` package.
- **Benefits:** Type safety, grouping related properties, and better validation support.

## 5. Avoid Deeply Nested Generics
- **Forbidden:** Do not use deeply nested generics like `Map<String, List<T>>` or `List<Map<String, Object>>` in method signatures or variable declarations.
- **Required:** Encapsulate the nested structure into a dedicated `record` or `class`.
- **Goal:** Improve readability and make the code's intent clearer.

**Good:**
```java
public record SubRegionGroup(List<SubRegionResponse> subRegionList) {}
// Then use:
Map<String, SubRegionGroup> subRegionGroupMap = ...
```

**Bad:**
```java
Map<String, List<SubRegionResponse>> subRegionListByRegionIdMap = ...
```

**Good:**
```java
@ConfigurationProperties(prefix = "app.security")
public record SecurityProperties(String secretKey, long tokenExpiration) {}
```

**Bad:**
```java
@Value("${app.security.secret-key}")
private String secretKey;
```

# CRUD & Advanced Search Pattern

Tiêu chuẩn triển khai CRUD, Advanced Filtering và Security Scoping cho các Entity trong hệ thống.

## 1. Directory Structure

Mỗi Entity mới phải tuân thủ cấu trúc gói sau:

- `.../{entity}/`
    - `{Entity}.java` (JPA Entity)
    - `{Entity}Repository.java` (Kế thừa JpaSpecificationExecutor)
    - `{Entity}Service.java`
    - `{Entity}Controller.java`
    - `{Entity}Mapper.java` (Mapstruct)
    - `dto/`
        - `{Entity}Request.java`
        - `{Entity}Response.java`
        - `filter/`
            - `{Entity}QueryRequest.java` (Kế thừa BaseQueryRequest)

## 2. Advanced Search (JPA Specification)

Tất cả các danh sách phải hỗ trợ lọc động:

- **QueryRequest**: Phải kế thừa `BaseQueryRequest<T>` và override method `build()`.
- **Logic Search**:
    - Luôn kiểm tra `organizationId` nếu Entity có quan hệ theo tổ chức.
    - Sử dụng `cb.like` cho tìm kiếm chuỗi (insensitive case).
    - Hỗ trợ `fromTime`/`toTime` sử dụng `createdAt`.

```java
public class XQueryRequest extends BaseQueryRequest<X> {
    @Override
    public Specification<X> build() {
        return (root, cq, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            // Thêm logic filter tại đây
            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}
```

## 3. Controller & UserContext

- **Tuyệt đối không** trích xuất JWT thủ công trong Controller.
- Luôn sử dụng `UserContext` làm tham số để lấy thông tin người dùng hiện tại (`orgId`, `role`).
- Endpoint lấy danh sách phải nhận `XQueryRequest`.

```java

@GetMapping
ResponseEntity<?> getAll(XQueryRequest request, UserContext ctx) {
    return ResponseEntity.ok(new SuccessApiResponse<>(service.getAll(request, ctx)));
}
```

## 4. Service Layer Scoping

Dữ liệu phải được giới hạn dựa trên vai trò của người gọi:

- **ADMIN**: Xem toàn bộ (không áp `organizationId`).
- **MANAGER/USER**: Luôn áp filter `organizationId = ctx.getOrgId()`.
- **Soft Delete**: Luôn sử dụng field `isDeleted` thay vì xóa vật lý.

## 5. DTO & Mapping

- **Request**: Sử dụng Validation annotations (`@NotBlank`, `@NotNull`, ...).
- **Response**: Phải bao gồm `id`, `createdAt`, `updatedAt` và các quan hệ cần thiết.
- **Mapper**: Sử dụng Mapstruct, cấu hình `componentModel = "spring"`.

## 6. Testing (TDD)

Mỗi Entity phải có ít nhất 3 loại test:

1. **RepositoryTest**: Kiểm tra các Specification (Filter logic).
2. **ServiceTest**: Kiểm tra Business logic và Security Scoping.
3. **ControllerTest**: Kiểm tra API contract và Argument Resolver.

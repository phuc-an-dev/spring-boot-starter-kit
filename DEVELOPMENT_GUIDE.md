# Entity Development Playbook (TDD & Best Practices)

Tài liệu này hướng dẫn quy trình Step-by-Step để tạo một Entity mới trong hệ thống, đảm bảo tuân thủ Package-by-Feature,
Soft Delete, TDD, và tối ưu hóa performance với Entity Graph.

---

## Bước 1: Khai báo Permission & Role

Mọi feature mới phải bắt đầu bằng việc định nghĩa quyền truy cập.

1. **Permission.java**: Thêm các enum theo format `ENTITY:ACTION`.
    * `NEW_ENTITY_CREATE("new_entity:create", "Description")`
    * `NEW_ENTITY_READ("new_entity:read", "Description")`
    * `NEW_ENTITY_UPDATE("new_entity:update", "Description")`
    * `NEW_ENTITY_DELETE("new_entity:delete", "Description")`
    * `NEW_ENTITY_FILTER("new_entity:filter", "Description")`
2. **Role.java**: Mặc định `Role.ADMIN` đã sử dụng `Set.of(Permission.values())`, nên permission mới sẽ tự động được gán
   cho Admin. Kiểm tra nếu cần gán cho `MANAGER`.

---

## Bước 2: Tạo Entity & Repository

Luôn áp dụng Soft Delete và Entity Graph.

1. **Entity**:
    * Extends `BaseEntity`.
    * Sử dụng `@SQLRestriction("is_deleted = false")`.
    * **Best Practice Entity Graph**: Khai báo `@NamedEntityGraph` ngay tại Entity để tối ưu hóa việc fetch các quan
      hệ (nếu có).
   ```java
   @NamedEntityGraph(name = "Entity.detail", attributeNodes = @NamedAttributeNode("relatedField"))
   public class NewEntity extends BaseEntity { ... }
   ```
2. **Repository**:
    * Extends `JpaRepository<Entity, String>` và `JpaSpecificationExecutor<Entity>`.
    * Sử dụng `@EntityGraph(value = "Entity.detail")` cho các hàm find nếu cần.

---

## Bước 3: Tạo DTOs & Mapper (MapStruct)

1. **RequestDTO**: Phải có Bean Validation (`@NotBlank`, `@Size`, v.v.).
2. **ResponseDTO**: Chứa các thông tin cần trả về, bao gồm `id`, `createdAt`, `updatedAt`.
3. **QueryRequestDTO**: Extends `BaseQueryRequest<Entity>` để thừa hưởng logic Advanced Search (sort, page, time
   filter).
4. **Mapper**: Khai báo Interface với `@Mapper(componentModel = "spring")`.

---

## Bước 4: TDD cho Service Layer (Ưu tiên số 1)

Viết Test trước khi viết Code xử lý.

1. **Tạo TestBuilder**: Tạo class `NewEntityTestBuilder` để cung cấp dữ liệu mẫu cho test.
2. **Viết Service Test**:
    * Mock `Repository` và `Mapper`.
    * Test các trường hợp: `create` thành công, `getById` thất bại ném `EntityNotFoundException`, `delete` thực hiện
      soft delete.
3. **Implement Service**: Viết code để pass các test case trên. Sử dụng `@Transactional` cho các hàm thay đổi dữ liệu.

---

## Bước 5: TDD cho Controller Layer

1. **Viết Controller Test**:
    * Sử dụng `@WebMvcTest`.
    * Mock `Service`.
    * Verify: HTTP Status, cấu trúc JSON trả về (phải nằm trong `SuccessApiResponse`).
2. **Implement Controller**:
    * Sử dụng `@RestController`, `@RequestMapping`.
    * Bọc kết quả trả về trong `ResponseEntity.ok(new SuccessApiResponse<>(...))`.

---

## Các quy tắc "Vàng" (Checklist)

- [ ] **Package-by-Feature**: Tất cả file liên quan nằm trong cùng một package (ví dụ: `com.example.service.feature.*`).
- [ ] **Soft Delete**: Entity có trường `isDeleted`, hàm delete trong Service chỉ set `isDeleted = true`.
- [ ] **Validation**: RequestDTO phải được validate bằng `@Valid` ở Controller.
- [ ] **Advanced Search**: QueryRequest phải extends `BaseQueryRequest` và implement hàm `build()` sử dụng
  `List<Predicate>` và `cb.and()`. Chú ý dùng `getFromInstant()` và `getToInstant()`.
    ```java
    @Override
    public Specification<Entity> build() {
        return (root, cq, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (StringUtils.hasText(this.name)) {
                predicates.add(cb.like(cb.lower(root.get("name")), "%" + this.name.toLowerCase() + "%"));
            }
            Instant from = getFromInstant();
            Instant to = getToInstant();
            if (from != null) predicates.add(cb.greaterThanOrEqualTo(root.get("createdAt"), from));
            if (to != null) predicates.add(cb.lessThanOrEqualTo(root.get("createdAt"), to));
            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
    ```
- [ ] **SuccessApiResponse**: Luôn trả về cấu trúc chuẩn của dự án.
- [ ] **Entity Graph**: Luôn cân nhắc dùng Entity Graph thay vì Eager loading để tránh N+1.
- [ ] **Auditing**: `BaseEntity` đảm bảo tự động điền `createdAt`, `createdBy`. (Đảm bảo `@EnableJpaAuditing` được cấu
  hình).
- [ ] **Braces**: Luôn sử dụng cặp ngoặc nhọn `{}` cho các câu lệnh `if`, `for`, `while`, kể cả khi chỉ có một dòng.
- [ ] **No Comments**: Tuyệt đối không để lại comment trong code (trừ Javadoc cho các API công khai nếu thực sự cần
  thiết).
- [ ] **No Blank Lines**: Không để các dòng trống (blank lines) thừa trong code. Mỗi class/method nên được viết liền
  mạch nhất có thể theo style của dự án.

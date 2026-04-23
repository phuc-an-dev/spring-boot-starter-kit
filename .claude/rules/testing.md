# Testing Conventions

## Layers

| Layer      | Annotation                                                  | Notes                                                     |
|------------|-------------------------------------------------------------|-----------------------------------------------------------|
| Controller | `@WebMvcTest` + `@AutoConfigureMockMvc(addFilters = false)` | Security filters disabled — test business logic, not auth |
| Service    | `@ExtendWith(MockitoExtension.class)`                       | Pure unit test, all deps mocked                           |
| Repository | `@DataJpaTest`                                              | H2 in-memory, `ddl-auto: create-drop`                     |

## Test data

Use builder classes in `src/test/.../testdata/`:

- `UserTestBuilder`, `LoginRequestTestBuilder`, `UserRequestTestBuilder`
- `LoginResponseTestBuilder`, `UserResponseTestBuilder`
- `TestConstants` for shared literals

## Naming

`given<Context>_when<Action>_then<Outcome>` — e.g. `givenValidLoginRequest_whenLogin_thenReturnLoginResponse`.

## Profile

The test profile is activated automatically via `src/test/resources/application.properties`. Test-specific config lives
in `src/test/resources/application-test.yml`.

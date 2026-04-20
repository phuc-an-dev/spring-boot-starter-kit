# CLAUDE.md

## Commands

```bash
./mvnw test                          # run all tests (H2, no MySQL needed)
./mvnw test -Dtest=ClassName#method  # single test
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev  # run dev (needs MySQL :3307 + .env)
./mvnw verify                        # tests + JaCoCo → target/site/jacoco/index.html
```

All secrets come from environment variables — copy `.env.example` → `.env` before running.

## Rules

- [Architecture decisions](.claude/rules/architecture.md)
- [Testing conventions](.claude/rules/testing.md)

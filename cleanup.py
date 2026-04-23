import os

def remove_blank_lines(content: str) -> str:
    lines = content.splitlines()
    lines = [line for line in lines if line.strip()]
    return '\n'.join(lines) + '\n'

def process_file(file_path: str):
    print(f"Processing: {file_path}")
    with open(file_path, 'r', encoding='utf-8') as f:
        content = f.read()

    new_content = remove_blank_lines(content)

    if new_content != content:
        with open(file_path, 'w', encoding='utf-8') as f:
            f.write(new_content)
        print(f"  → Updated")
    else:
        print(f"  → No changes")

def main():
    base_dir = '/Users/phamtrinhanphuc/an phuc/authentication-service/'
    paths = [
        'src/main/java/com/example/authenticationservice/subregion/',
        'src/main/java/com/example/authenticationservice/region/',
        'src/main/java/com/example/authenticationservice/global/',
        'src/main/java/com/example/authenticationservice/user/',
        'src/main/java/com/example/authenticationservice/auth/',
        'src/main/java/com/example/authenticationservice/token/',
        'src/main/java/com/example/authenticationservice/verification/',
        'src/test/java/com/example/authenticationservice/'
    ]

    total = 0
    updated = 0

    for rel_path in paths:
        path = os.path.join(base_dir, rel_path)
        if not os.path.exists(path):
            print(f"Skipping (not found): {path}")
            continue

        if os.path.isfile(path):
            if path.endswith('.java'):
                process_file(path)
                total += 1
        else:
            for root, dirs, files in os.walk(path):
                for file in files:
                    if file.endswith('.java'):
                        process_file(os.path.join(root, file))
                        total += 1

    print(f"\nDone. Processed {total} file(s).")

if __name__ == '__main__':
    main()
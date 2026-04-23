import os
import re

def remove_comments(content):
    # Remove multi-line comments /* ... */
    content = re.sub(r'/\*.*?\*/', '', content, flags=re.DOTALL)
    # Remove single-line comments // ...
    content = re.sub(r'//.*', '', content)
    return content

def add_braces(content):
    # This regex handles if/for/while without braces.
    # It matches the keyword, the condition (handling one level of nested parens),
    # and then the following statement if it doesn't start with {
    
    kw_cond = r'(\b(?:if|for|while)\s*\((?:[^()]*|\([^()]*\))*\))'
    pattern = kw_cond + r'(?!\s*\{)\s*([^;{]+;)'
    
    def replace_with_braces(match):
        full_kw_cond = match.group(1)
        stmt = match.group(2).strip()
        return f"{full_kw_cond} {{ {stmt} }}"
    
    # Apply multiple times to handle nested if's without braces if any
    new_content = re.sub(pattern, replace_with_braces, content)
    while new_content != content:
        content = new_content
        new_content = re.sub(pattern, replace_with_braces, content)
    return content

def remove_blank_lines(content):
    lines = content.splitlines()
    lines = [line for line in lines if line.strip()]
    return '\n'.join(lines)

def process_file(file_path):
    print(f"Processing: {file_path}")
    with open(file_path, 'r', encoding='utf-8') as f:
        content = f.read()
    
    content = remove_comments(content)
    content = add_braces(content)
    
    # Special case for SubRegionService
    if "SubRegionService.java" in file_path:
        # Standardize getAll - using a more flexible regex
        content = re.sub(
            r'public PageResponse<SubRegionResponse> getAll\(SubRegionQueryRequest request\) \{.*?\}',
            '''public PageResponse<SubRegionResponse> getAll(SubRegionQueryRequest request) {
Page<SubRegionResponse> page = subRegionRepository.findAll(request.build(), request.getPageable()).map(subRegionMapper::toResponse);
return new PageResponse<>(page);
}''',
            content,
            flags=re.DOTALL
        )
        # Standardize getById
        content = re.sub(
            r'public SubRegionResponse getById\(String id\) \{.*?\}',
            '''public SubRegionResponse getById(String id) {
SubRegion subRegion = subRegionRepository.findById(id).orElseThrow(() -> new EntityNotFoundException("Sub-region not found"));
return subRegionMapper.toResponse(subRegion);
}''',
            content,
            flags=re.DOTALL
        )

    content = remove_blank_lines(content)

    with open(file_path, 'w', encoding='utf-8') as f:
        f.write(content)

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
    
    for rel_path in paths:
        path = os.path.join(base_dir, rel_path)
        if not os.path.exists(path):
            continue
        if os.path.isfile(path):
            if path.endswith('.java'):
                process_file(path)
        else:
            for root, dirs, files in os.walk(path):
                for file in files:
                    if file.endswith('.java'):
                        process_file(os.path.join(root, file))

if __name__ == '__main__':
    main()

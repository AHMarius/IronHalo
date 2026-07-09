#!/usr/bin/env bash
set -euo pipefail

usage() {
    echo "Usage: $0 -o output_file [files or directories ...]"
    exit 1
}

output=""
inputs=()

while [[ $# -gt 0 ]]; do
    case "$1" in
        -o|--output)
            [[ $# -ge 2 ]] || usage
            output="$2"
            shift 2
            ;;
        -h|--help)
            usage
            ;;
        --)
            shift
            while [[ $# -gt 0 ]]; do
                inputs+=("$1")
                shift
            done
            ;;
        *)
            inputs+=("$1")
            shift
            ;;
    esac
done

[[ -n "$output" ]] || usage
[[ ${#inputs[@]} -gt 0 ]] || usage

if [[ -e "$output" && -d "$output" ]]; then
    echo "Error: output path '$output' is a directory" >&2
    exit 1
fi

output_abs=$(realpath -m -- "$output")
: > "$output"

process_file() {
    local file="$1"
    printf -- '---- %s ----\n' "$file" >> "$output"
    cat -- "$file" >> "$output"
    printf '\n' >> "$output"
}

for item in "${inputs[@]}"; do
    if [[ -f "$item" ]]; then
        [[ $(realpath -m -- "$item") == "$output_abs" ]] && continue
        process_file "$item"
    elif [[ -d "$item" ]]; then
        while IFS= read -r file; do
            [[ $(realpath -m -- "$file") == "$output_abs" ]] && continue
            [[ -f "$file" ]] && process_file "$file"
        done < <(find "$item" -type f | LC_ALL=C sort)
    else
        echo "Warning: '$item' is not a valid file or directory" >&2
    fi
done

echo "Done. Output written to '$output'"

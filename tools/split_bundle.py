"""Split a bundle file into source files.

Bundle format: lines of the form `//// FILE: relative/path` start a new file; everything up to the
next marker is its content. Paths are relative to the directory given as the second argument.
Writes LF line endings.
"""
import os
import sys


def main():
    bundle, root = sys.argv[1], sys.argv[2]
    current = None
    lines = []
    count = 0

    def flush():
        nonlocal count
        if current is None:
            return
        path = os.path.join(root, current)
        os.makedirs(os.path.dirname(path), exist_ok=True)
        text = "".join(lines).strip("\n") + "\n"
        with open(path, "w", encoding="utf-8", newline="\n") as f:
            f.write(text)
        count += 1

    with open(bundle, encoding="utf-8") as f:
        for line in f:
            if line.startswith("//// FILE: "):
                flush()
                current = line[len("//// FILE: "):].strip()
                lines = []
            else:
                lines.append(line)
    flush()
    print(f"wrote {count} files")


if __name__ == "__main__":
    main()

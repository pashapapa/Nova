#!/bin/bash
# Usage: bash push_to_github.sh "commit message"
#
# Аутентификация настраивается ОДИН раз и НЕ хранится в этом файле:
#   - либо `gh auth login`,
#   - либо git credential helper / Keychain,
#   - либо разово: git remote set-url origin https://<TOKEN>@github.com/pashapapa/Nova.git
# Токен в коде не храните — он попадёт в репозиторий.

cd "$(dirname "$0")"

MSG="${1:-update}"

git add -A
git commit -m "$MSG"
git push

echo "Done! Check https://github.com/pashapapa/Nova"

#!/usr/bin/env bash
# Сохраняет текущие данные (команды, игроки, матчи, рынки, трансферы) в db/03_seed.sql.
# Этот файл коммитится в репозиторий: тогда `docker compose up` даёт реальные данные без API-ключа.
set -euo pipefail
cd "$(dirname "$0")/.."
docker exec football-db pg_dump -U football -d football --data-only --no-owner \
  -t team -t player -t match -t market -t outcome -t transfer > db/03_seed.sql
echo "Готово: db/03_seed.sql ($(wc -l < db/03_seed.sql) строк)"

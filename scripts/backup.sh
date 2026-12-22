#!/usr/bin/env bash

set -euo pipefail
umask 077

: "${DB_USER:?DB_USER må være satt}"
DB_HOST="${DB_HOST:-localhost}"
DB_PORT="${DB_PORT:-5432}"
DB_NAME="${DB_NAME:-bussforsinkelse}"
BACKUP_DIR="${BACKUP_DIR:-$HOME/bussbackup}"
KEEP_DAYS="${KEEP_DAYS:-14}"

mkdir -p "$BACKUP_DIR"
target="$BACKUP_DIR/$DB_NAME-$(date +%Y-%m-%d_%H%M%S).dump"

# Skriv til en midlertidig fil
trap 'rm -f "$target.part"' EXIT
pg_dump -w -Fc -h "$DB_HOST" -p "$DB_PORT" -U "$DB_USER" -f "$target.part" "$DB_NAME"
mv "$target.part" "$target"

# Sletter gamle filer når en ny backup er funnet
find "$BACKUP_DIR" -maxdepth 1 -name "$DB_NAME-*.dump" -mtime +"$KEEP_DAYS" -delete

echo "$(date -Is) Lagret $target ($(du -h "$target" | cut -f1))"

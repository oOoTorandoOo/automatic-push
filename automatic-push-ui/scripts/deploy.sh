#!/usr/bin/env bash
# 发布 H5 到生产目录。服务器免密登录。
# 用法（在 automatic-push-ui 目录）:
#   ./scripts/deploy.sh
#   SKIP_BUILD=1 ./scripts/deploy.sh
set -euo pipefail

DEPLOY_USER="${DEPLOY_USER:-root}"
SSH_PORT="${SSH_PORT:-22}"
SERVER="${DEPLOY_HOST:-139.196.111.6}"

REMOTE_WEB_ROOT="/opt/front/prod/yshan-push-web"
REMOTE_H5_DIR="${REMOTE_WEB_ROOT}/h5"
REMOTE_BACKUP_DIR="${REMOTE_WEB_ROOT}/backup"

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
DIST="${ROOT}/dist/build/h5"
SSH_OPTS=(-p "${SSH_PORT}" -o BatchMode=yes)

log() {
  printf '[%s] %s\n' "$(date '+%Y-%m-%d %H:%M:%S')" "$*"
}

cd "${ROOT}"

if [[ "${SKIP_BUILD:-0}" != "1" ]]; then
  log "开始打包 H5"
  npm run build:h5
fi

if [[ ! -f "${DIST}/index.html" ]]; then
  log "未找到 ${DIST}/index.html"
  exit 1
fi

STAMP="$(date '+%Y%m%d%H%M%S')"
log "备份远端 ${REMOTE_H5_DIR} -> ${REMOTE_BACKUP_DIR}/h5-${STAMP}"
ssh "${SSH_OPTS[@]}" "${DEPLOY_USER}@${SERVER}" "bash -s" -- "${REMOTE_H5_DIR}" "${REMOTE_BACKUP_DIR}" "${STAMP}" <<'EOF'
set -euo pipefail
h5_dir="$1"
backup_dir="$2"
stamp="$3"
mkdir -p "${backup_dir}" "${h5_dir}"
if [[ -n "$(ls -A "${h5_dir}" 2>/dev/null || true)" ]]; then
  cp -a "${h5_dir}" "${backup_dir}/h5-${stamp}"
fi
EOF

log "同步 ${DIST}/ -> ${DEPLOY_USER}@${SERVER}:${REMOTE_H5_DIR}/"
rsync -az --delete -e "ssh ${SSH_OPTS[*]}" "${DIST}/" "${DEPLOY_USER}@${SERVER}:${REMOTE_H5_DIR}/"

log "发布完成"

#!/usr/bin/env bash

set -euo pipefail

# =========================
# 一键部署配置（可按需修改）
# 执行命令：../scripts/deploy.sh -h <server_ip>
# =========================
DEPLOY_USER="${DEPLOY_USER:-root}"
SSH_PORT="${SSH_PORT:-22}"

SERVERS=(
   "129.0.0.1"
)

PROJECT_ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
MODULE_NAME="automatic-push-web"
JAR_NAME="automatic-push-web.jar"
LOCAL_JAR="${PROJECT_ROOT}/${MODULE_NAME}/target/${JAR_NAME}"

# 远端部署目录（默认 /opt/push，可通过环境变量覆盖）
REMOTE_APP_DIR="${REMOTE_APP_DIR:-/opt/push}"
REMOTE_LOG_DIR="${REMOTE_LOG_DIR:-${REMOTE_APP_DIR}/logs}"
REMOTE_BACKUP_DIR="${REMOTE_BACKUP_DIR:-${REMOTE_APP_DIR}/backup}"

# 远端启动脚本（按你的服务器已有脚本启动）
REMOTE_START_SCRIPT="${REMOTE_START_SCRIPT:-/opt/push/server_start.sh}"

# 可选：手动指定远端 Java（不指定则自动探测）
REMOTE_JAVA_BIN="${REMOTE_JAVA_BIN:-}"
REMOTE_JAVA_HOME="/usr/local/java"

# 进程匹配关键字（默认按 jar 名匹配，可按需覆盖）
PROCESS_KEYWORD="${PROCESS_KEYWORD:-${JAR_NAME}}"

# 启动后校验等待秒数
STARTUP_WAIT_SECONDS="${STARTUP_WAIT_SECONDS:-20}"

# 停止旧进程后等待确认秒数
STOP_WAIT_SECONDS="${STOP_WAIT_SECONDS:-10}"

# 是否跳过打包：SKIP_BUILD=1 ./scripts/deploy.sh
SKIP_BUILD="1"

TARGET_HOST=""

log() {
  printf '[%s] %s\n' "$(date '+%Y-%m-%d %H:%M:%S')" "$*"
}

usage() {
  cat <<'EOF'
用法:
  ../scripts/deploy.sh
  ../scripts/deploy.sh -h106.75.213.45
  ../scripts/deploy.sh -h 106.75.213.45
  ../scripts/deploy.sh --host=106.75.213.45

说明:
  不传参数: 按 SERVERS 配置部署
  传 host 参数: 仅部署到指定单台服务器
EOF
}

parse_args() {
  while [[ $# -gt 0 ]]; do
    case "$1" in
      -h*)
        if [[ "$1" == "-h" ]]; then
          shift
          if [[ $# -eq 0 ]]; then
            log "错误：-h 后必须跟服务器IP"
            usage
            exit 1
          fi
          TARGET_HOST="$1"
        else
          TARGET_HOST="${1#-h}"
        fi
        ;;
      --host=*)
        TARGET_HOST="${1#--host=}"
        ;;
      --host)
        shift
        if [[ $# -eq 0 ]]; then
          log "错误：--host 后必须跟服务器IP"
          usage
          exit 1
        fi
        TARGET_HOST="$1"
        ;;
      --help|-?)
        usage
        exit 0
        ;;
      *)
        log "错误：不支持的参数 -> $1"
        usage
        exit 1
        ;;
    esac
    shift
  done
}

build_jar() {
  if [[ "${SKIP_BUILD}" == "1" ]]; then
    log "跳过打包（SKIP_BUILD=1）"
    return
  fi

  log "开始执行 Maven 打包..."
  (
    cd "${PROJECT_ROOT}"
    mvn -pl "${MODULE_NAME}" -am clean package -DskipTests
  )
  log "Maven 打包完成"
}

validate_local_jar() {
  if [[ ! -f "${LOCAL_JAR}" ]]; then
    log "错误：未找到 JAR 文件 -> ${LOCAL_JAR}"
    exit 1
  fi
}

deploy_one_server() {
  local server_ip="$1"
  local host="${DEPLOY_USER}@${server_ip}"
  local ts
  ts="$(date '+%Y%m%d_%H%M%S')"

  log "[${server_ip}] 开始部署"

  ssh -p "${SSH_PORT}" "${host}" "mkdir -p '${REMOTE_APP_DIR}' '${REMOTE_LOG_DIR}' '${REMOTE_BACKUP_DIR}'"

  # 先备份远端旧包（如果存在）
  ssh -p "${SSH_PORT}" "${host}" "if [ -f '${REMOTE_APP_DIR}/${JAR_NAME}' ]; then cp '${REMOTE_APP_DIR}/${JAR_NAME}' '${REMOTE_BACKUP_DIR}/${JAR_NAME}.${ts}'; fi"

  # 上传新包（先传临时文件，再原子替换）
  scp -P "${SSH_PORT}" "${LOCAL_JAR}" "${host}:${REMOTE_APP_DIR}/${JAR_NAME}.new"
  ssh -p "${SSH_PORT}" "${host}" "mv '${REMOTE_APP_DIR}/${JAR_NAME}.new' '${REMOTE_APP_DIR}/${JAR_NAME}'"

  # 启动前先检查是否有旧进程：有则 kill，并确认目标 Java 进程数为 0；否则中止部署，避免双实例
  if ! ssh -p "${SSH_PORT}" "${host}" \
    "PROCESS_KEYWORD='${PROCESS_KEYWORD}' STOP_WAIT_SECONDS='${STOP_WAIT_SECONDS}' bash -s" <<'REMOTE_STOP_SCRIPT'
set -e

find_target_pids() {
  ps -ww -eo pid=,comm=,args= | awk -v kw="${PROCESS_KEYWORD}" '
    index($0, kw) > 0 && ($2 == "java" || $2 ~ /\/java$/) {print $1}
  '
}

print_target_processes() {
  ps -ww -eo pid=,comm=,args= | awk -v kw="${PROCESS_KEYWORD}" '
    index($0, kw) > 0 && ($2 == "java" || $2 ~ /\/java$/) {print}
  '
}

OLD_PIDS=$(find_target_pids || true)
if [ -z "${OLD_PIDS}" ]; then
  echo '[INFO] no old java process found, skip kill'
  exit 0
fi

echo '[INFO] found old java process, killing:' ${OLD_PIDS}
kill -9 ${OLD_PIDS} || true

i=1
while [ ${i} -le "${STOP_WAIT_SECONDS}" ]; do
  REMAINING_PIDS=$(find_target_pids || true)
  if [ -z "${REMAINING_PIDS}" ]; then
    echo '[INFO] old java process stopped'
    exit 0
  fi
  sleep 1
  i=$((i + 1))
done

echo '[ERROR] target java process still running after kill:' ${REMAINING_PIDS} >&2
print_target_processes >&2 || true
exit 1
REMOTE_STOP_SCRIPT
  then
    log "[${server_ip}] 停止旧进程失败：检测到旧进程仍在运行，已中止本机部署，避免启动双实例"
    return 1
  fi

  # 使用服务器上的启动脚本启动项目（在脚本所在目录执行，避免相对路径失败）
  ssh -p "${SSH_PORT}" "${host}" "
    if [ ! -f '${REMOTE_START_SCRIPT}' ]; then
      echo 'ERROR: start script not found: ${REMOTE_START_SCRIPT}' >&2
      exit 1
    fi

    # 尝试加载远端环境，避免非交互 SSH 会话缺少 PATH/JAVA_HOME
    if [ -f /etc/profile ]; then . /etc/profile; fi
    if [ -f ~/.bash_profile ]; then . ~/.bash_profile; fi
    if [ -f ~/.bashrc ]; then . ~/.bashrc; fi

    # 非交互 SSH 常没有 UTF-8 locale，JVM 默认编码会变成 ASCII，中文日志变成问号
    export LANG=C.UTF-8
    export LC_ALL=C.UTF-8
    export JAVA_TOOL_OPTIONS=\"\${JAVA_TOOL_OPTIONS:-} -Dfile.encoding=UTF-8 -Dsun.jnu.encoding=UTF-8\"

    JAVA_BIN='${REMOTE_JAVA_BIN}'
    JAVA_HOME_CANDIDATE='${REMOTE_JAVA_HOME}'

    if [ -n "\${JAVA_HOME_CANDIDATE}" ] && [ -x "\${JAVA_HOME_CANDIDATE}/bin/java" ]; then
      JAVA_BIN="\${JAVA_HOME_CANDIDATE}/bin/java"
    fi
    if [ -z "\${JAVA_BIN}" ]; then
      JAVA_BIN=\$(command -v java || true)
    fi
    if [ -z "\${JAVA_BIN}" ]; then
      for CANDIDATE in /usr/bin/java /usr/local/bin/java /usr/java/latest/bin/java /usr/lib/jvm/java/bin/java /usr/local/java/bin/java /opt/java/bin/java; do
        if [ -x "\${CANDIDATE}" ]; then
          JAVA_BIN="\${CANDIDATE}"
          break
        fi
      done
    fi
    if [ -z "\${JAVA_BIN}" ]; then
      echo 'ERROR: java not found on remote host. Please set REMOTE_JAVA_BIN or REMOTE_JAVA_HOME.' >&2
      exit 127
    fi

    export JAVA_HOME=\"\$(cd \"\$(dirname \"\${JAVA_BIN}\")/..\" && pwd)\"
    export PATH=\"\$(dirname \"\${JAVA_BIN}\"):\${PATH}\"
    echo '[INFO] use java:' "\${JAVA_BIN}"
    echo '[INFO] JAVA_HOME='"\${JAVA_HOME}"
    echo '[INFO] LANG='"\${LANG}" 'LC_ALL='"\${LC_ALL}"
    echo '[INFO] file.encoding via JAVA_TOOL_OPTIONS'

    START_DIR=\$(dirname '${REMOTE_START_SCRIPT}')
    START_FILE=\$(basename '${REMOTE_START_SCRIPT}')
    cd \"\${START_DIR}\"
    chmod +x \"\${START_FILE}\"
    echo '[INFO] run start script:' \"\${START_DIR}/\${START_FILE}\"
    /bin/bash \"\${START_FILE}\"
  "

  # 启动后校验：轮询等待，必须且只能检测到 1 个目标 Java 进程才判定部署成功
  if ssh -p "${SSH_PORT}" "${host}" \
    "PROCESS_KEYWORD='${PROCESS_KEYWORD}' STARTUP_WAIT_SECONDS='${STARTUP_WAIT_SECONDS}' bash -s" <<'REMOTE_VERIFY_SCRIPT'
set -e

find_target_pids() {
  ps -ww -eo pid=,comm=,args= | awk -v kw="${PROCESS_KEYWORD}" '
    index($0, kw) > 0 && ($2 == "java" || $2 ~ /\/java$/) {print $1}
  '
}

print_target_processes() {
  ps -ww -eo pid=,comm=,args= | awk -v kw="${PROCESS_KEYWORD}" '
    index($0, kw) > 0 && ($2 == "java" || $2 ~ /\/java$/) {print}
  '
}

i=1
while [ ${i} -le "${STARTUP_WAIT_SECONDS}" ]; do
  NEW_PIDS=$(find_target_pids || true)
  PROCESS_COUNT=$(printf '%s\n' "${NEW_PIDS}" | awk 'NF {count++} END {print count + 0}')

  if [ "${PROCESS_COUNT}" -eq 1 ]; then
    echo "${NEW_PIDS}"
    exit 0
  fi

  if [ "${PROCESS_COUNT}" -gt 1 ]; then
    echo '[ERROR] more than one target java process found after startup:' ${NEW_PIDS} >&2
    print_target_processes >&2 || true
    echo '[ERROR] stopping duplicated target java processes to avoid double instances' >&2
    kill -9 ${NEW_PIDS} || true
    exit 2
  fi

  sleep 1
  i=$((i + 1))
done

echo '[ERROR] no target java process found after startup' >&2
exit 1
REMOTE_VERIFY_SCRIPT
  then
    log "[${server_ip}] 部署成功（进程已启动）"
  else
    log "[${server_ip}] 启动失败：${STARTUP_WAIT_SECONDS}s 内未检测到唯一目标进程，开始回传日志"
    ssh -p "${SSH_PORT}" "${host}" "tail -n 80 '${REMOTE_LOG_DIR}/push.log' || true"
    return 1
  fi
}

main() {
  parse_args "$@"

  local deploy_servers=("${SERVERS[@]}")
  if [[ -n "${TARGET_HOST}" ]]; then
    deploy_servers=("${TARGET_HOST}")
  fi

  log "部署开始，目标服务器: ${deploy_servers[*]}"

  build_jar
  validate_local_jar

  local failed=0

  for ip in "${deploy_servers[@]}"; do
    if ! deploy_one_server "${ip}"; then
      log "[${ip}] 部署失败"
      failed=1
    fi
  done

  if [[ "${failed}" -ne 0 ]]; then
    log "部署完成：部分服务器失败，请查看上方日志"
    exit 1
  fi

  log "部署完成：全部服务器成功"
}

main "$@"

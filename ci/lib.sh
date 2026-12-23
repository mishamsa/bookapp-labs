# Спільні функції перевірки
set -euo pipefail
B=localhost:8080
start() { # команда запуску; чекає, доки порт відповість
  "$@" > out/app.log 2>&1 &
  trap 'kill %1 2>/dev/null || true' EXIT
  for _ in $(seq 60); do curl -s -o /dev/null "$B/" && return; sleep 2; done
  tail -50 out/app.log; exit 1
}
check() { # очікуваний код, метод, шлях, далі аргументи curl
  local want=$1 method=$2 path=$3; shift 3
  local got; got=$(curl -s -o /tmp/body -w '%{http_code}' -X "$method" "$B$path" "$@")
  echo "\$ $method $path"; echo "HTTP $got $(head -c 500 /tmp/body)"
  [ "$got" = "$want" ] || { echo "expected $want"; exit 1; }
}
json() { check "$1" "$2" "$3" -H 'Content-Type: application/json' -d "$4" "${@:5}"; }

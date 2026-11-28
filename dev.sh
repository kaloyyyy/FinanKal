#!/usr/bin/env bash
# Local dev: compiles engine and api first (stops on the first failure), then runs each component
# in its own tmux tab. Click a tab or Alt-Left/Right to switch. Ctrl-C stops everything.
# Usage: ./dev.sh            # all components
#        ./dev.sh engine ui  # only the ones you name (ui | api | engine)
set -euo pipefail
cd "$(dirname "$0")"
ROOT=$PWD

components=("$@")
[ ${#components[@]} -eq 0 ] && components=(engine api ui)
for c in "${components[@]}"; do
  case $c in
    ui|api|engine) ;;
    *) echo "unknown component: $c (use ui, api, engine)"; exit 1 ;;
  esac
done

build_engine() {
  protoc -I proto \
    --go_out=engine-go/finance --go_opt=paths=source_relative \
    --go-grpc_out=engine-go/finance --go-grpc_opt=paths=source_relative \
    proto/finance.proto
  (cd engine-go && go build -o bin/server ./cmd/server)
}

build_api() {
  # Maven regenerates Java gRPC + OpenAPI sources from proto during the build.
  mvn -q -pl api-spring -am clean package -DskipTests
}

build_ui() {
  # No build step: the ui runs under `npm run dev` below.
  (cd finankal-ui && { [ -d node_modules ] || npm install; })
}

for c in "${components[@]}"; do
  echo "== [$c] compiling"
  "build_$c"
done
echo "== build ok, starting components"

# Private tmux server, so the settings below never touch your own tmux.
t() { tmux -L finankal -f /dev/null "$@"; }
if t has-session 2>/dev/null; then
  echo "already running; attach with: tmux -L finankal attach"; exit 1
fi

# run <name> <dir> <command> in its own tab.
run() {
  if t has-session 2>/dev/null; then
    t new-window -d -t finankal: -n "$1" -c "$ROOT/$2" "$3"
  else
    # remain-on-exit keeps a crashed component's log on screen.
    t start-server \; set -g history-limit 50000 \; \
      new-session -d -s finankal -n "$1" -c "$ROOT/$2" "$3" \; \
      set -g remain-on-exit on \; set -g mouse on \; \
      set -g status-right "click tab / Alt-arrows: switch | Ctrl-C: stop all " \; \
      set -g status-right-length 60 \; \
      bind -n M-Left previous-window \; bind -n M-Right next-window \; \
      bind -n C-c kill-session
    # Ctrl-C (or script exit) stops every component.
    trap 't kill-server 2>/dev/null || true' EXIT
  fi
}

for c in "${components[@]}"; do
  case $c in
    engine) run engine engine-go "./bin/server" ;;
    api)    run api . "java -jar $(ls api-spring/target/*.jar | grep -v plain | head -1) --spring.profiles.active=local" ;; # local profile sets grpc.client.host
    ui)     run ui finankal-ui "npm run dev" ;; # vite dev keeps hot reload
  esac
done
TMUX= t attach -t finankal

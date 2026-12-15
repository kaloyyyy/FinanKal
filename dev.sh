#!/usr/bin/env bash
# Local dev: compiles engine and api first (stops on the first failure), then runs each component
# in its own tmux tab. Ctrl-C stops everything.
# Usage: ./dev.sh                    # all components
#        ./dev.sh engine ui          # only the ones you name (ui | api | engine)
#        ./dev.sh restart api engine # from another terminal: rebuild + restart running tabs
# In the tabs: click or Alt-1..3 / Alt-Left/Right to switch, Alt-r rebuilds + restarts this tab.
set -euo pipefail
cd "$(dirname "$0")"
ROOT=$PWD

# restart = from the user or Alt-r; _rebuild = what a restarted tab runs; _serve = first launch.
action=up
case ${1:-} in restart|_rebuild|_serve) action=$1; shift ;; esac

components=("$@")
if [ ${#components[@]} -eq 0 ]; then
  [ $action = up ] || { echo "name a component: ui, api, engine"; exit 1; }
  components=(engine api ui)
fi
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

# start <component> replaces this shell with the running component.
start() {
  case $1 in
    engine) cd engine-go; exec ./bin/server ;;
    api)    exec java -jar "$(ls api-spring/target/*.jar | grep -v plain | head -1)" --spring.profiles.active=local ;; # local profile sets grpc.client.host
    ui)     cd finankal-ui; NO_HMR=${NO_HMR-1} exec npm run dev ;; # no hot reload by default (a phone file picker reloads the page); NO_HMR= ./dev.sh ui brings it back
  esac
}

# Private tmux server, so the settings below never touch your own tmux.
t() { tmux -L finankal -f /dev/null "$@"; }

case $action in
  _serve) start "${components[0]}" ;;
  _rebuild)
    echo "== [${components[0]}] rebuilding"
    "build_${components[0]}"
    start "${components[0]}" ;;
  restart)
    # A failed rebuild leaves the tab marked as stopped, with the error on screen.
    for c in "${components[@]}"; do
      t respawn-pane -k -t "finankal:=$c" "'$ROOT/dev.sh' _rebuild $c"
    done
    exit ;;
esac

if t has-session 2>/dev/null; then
  echo "already running; attach with: tmux -L finankal attach"; exit 1
fi

for c in "${components[@]}"; do
  echo "== [$c] compiling"
  "build_$c"
done
echo "== build ok, starting components"

# Green dot = running, red cross = exited.
dot='#{?pane_dead,#[fg=colour203]✗,#[fg=colour114]●}'

for c in "${components[@]}"; do
  cmd="'$ROOT/dev.sh' _serve $c"
  if t has-session 2>/dev/null; then
    t new-window -d -t finankal: -n "$c" "$cmd"
  else
    # remain-on-exit keeps a crashed component's log on screen.
    t start-server \; set -g history-limit 50000 \; set -g base-index 1 \; \
      new-session -d -s finankal -n "$c" "$cmd" \; \
      set -g remain-on-exit on \; set -g mouse on \; \
      set -g status-position top \; \
      set -g status-style "bg=colour235,fg=colour250" \; \
      set -g status-left " FinanKal " \; set -g status-left-length 20 \; \
      set -g status-right "Alt-r restart | Alt-1..3 switch | Ctrl-C stop all " \; \
      set -g status-right-length 60 \; \
      set -g window-status-separator " " \; \
      set -g window-status-format " #I #W $dot " \; \
      set -g window-status-current-style "bg=colour24,fg=colour231,bold" \; \
      set -g window-status-current-format " #I #W $dot " \; \
      bind -n M-Left previous-window \; bind -n M-Right next-window \; \
      bind -n M-1 select-window -t :1 \; bind -n M-2 select-window -t :2 \; \
      bind -n M-3 select-window -t :3 \; \
      bind -n M-r run-shell "'$ROOT/dev.sh' restart '#{window_name}'" \; \
      bind -n C-c kill-session
    # Ctrl-C (or script exit) stops every component.
    trap 't kill-server 2>/dev/null || true' EXIT
  fi
done
TMUX= tmux -u -L finankal attach -t finankal

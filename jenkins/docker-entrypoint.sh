#!/bin/bash
# Fix Docker socket permissions so the jenkins user can use Docker
# This is needed because the host docker group GID may differ from the container's
if [ -S /var/run/docker.sock ]; then
    chmod 666 /var/run/docker.sock
fi

exec /usr/bin/tini -- /usr/local/bin/jenkins.sh

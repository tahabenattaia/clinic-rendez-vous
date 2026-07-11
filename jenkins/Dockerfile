# ── Custom Jenkins image ─────────────────────────────────────────────────────
# Extends the official LTS Jenkins image with:
#   • Docker CLI  (Docker-out-of-Docker via socket mount)
#   • Maven 3.9
# Trivy is executed from its own Docker image at pipeline runtime — no
# installation needed here.
# ─────────────────────────────────────────────────────────────────────────────
FROM jenkins/jenkins:lts-jdk17

USER root

# ── System packages ──────────────────────────────────────────────────────────
RUN apt-get update && apt-get install -y --no-install-recommends \
        ca-certificates \
        curl \
        gnupg \
        lsb-release \
        maven \
    && rm -rf /var/lib/apt/lists/*

# ── Docker CLI ───────────────────────────────────────────────────────────────
RUN install -m 0755 -d /etc/apt/keyrings \
    && curl -fsSL https://download.docker.com/linux/debian/gpg \
       | gpg --dearmor -o /etc/apt/keyrings/docker.gpg \
    && chmod a+r /etc/apt/keyrings/docker.gpg \
    && echo \
       "deb [arch=$(dpkg --print-architecture) signed-by=/etc/apt/keyrings/docker.gpg] \
       https://download.docker.com/linux/debian \
       $(lsb_release -cs) stable" \
       > /etc/apt/sources.list.d/docker.list \
    && apt-get update \
    && apt-get install -y --no-install-recommends docker-ce-cli \
    && rm -rf /var/lib/apt/lists/*

# Allow the jenkins user to call docker commands via the mounted socket
RUN groupadd -f docker && usermod -aG docker jenkins

# Entrypoint script that fixes the docker socket permissions at container start
COPY docker-entrypoint.sh /docker-entrypoint.sh
RUN chmod +x /docker-entrypoint.sh

# ── Pre-install essential Jenkins plugins ────────────────────────────────────
USER jenkins
RUN jenkins-plugin-cli --plugins \
        git \
        workflow-aggregator \
        pipeline-stage-view \
        docker-workflow \
        sonar \
        jacoco \
        credentials-binding \
        pipeline-utility-steps \
        timestamper \
        build-timeout \
        ws-cleanup \
        blueocean

ENTRYPOINT ["/docker-entrypoint.sh"]

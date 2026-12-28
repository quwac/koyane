FROM public.ecr.aws/supabase/edge-runtime:v1.84.1@sha256:a2aaa904f7e51b98b5167dc7a5e7e07b60f19097fc35dfa817bced48d7a8da35 AS runtime

RUN apt-get update \
    && apt-get install --yes --no-install-recommends --only-upgrade libc6=2.36-9+deb12u15

# Keep the native inference library and resolve the loader on each target CPU.
RUN set -eu; \
    mkdir -p /rootfs/var/lib/dpkg /rootfs/tmp; \
    chmod 1777 /rootfs/tmp; \
    ldd /usr/local/bin/edge-runtime /usr/lib/libonnxruntime.so > /deps; \
    cat /deps; \
    if grep -q 'not found' /deps; then exit 1; fi; \
    cp -L --parents /usr/local/bin/edge-runtime /etc/debian_version \
        /etc/ssl/certs/ca-certificates.crt /etc/os-release \
        $(awk '$2 == "=>" {print $3} $1 ~ /^\// && $2 ~ /^\(/ {print $1}' /deps | sort -u) /rootfs; \
    cp -a --parents /usr/lib/libonnxruntime.so* /rootfs; \
    dpkg-query -s base-files libc6 libgcc-s1 libstdc++6 ca-certificates > /rootfs/var/lib/dpkg/status

FROM scratch
COPY --from=runtime /rootfs/ /
ENTRYPOINT ["/usr/local/bin/edge-runtime"]

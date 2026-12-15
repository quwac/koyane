FROM public.ecr.aws/supabase/edge-runtime:v1.81.0@sha256:983aae7961cf5bded37453013831f4764cd00c91c3cde2eb330b8287fa6f7cc3

RUN apt-get update \
    && apt-get install --yes --no-install-recommends --only-upgrade \
        bsdutils libblkid1 libc-bin libc6 libmount1 \
        libpam-modules libpam-modules-bin libpam-runtime libpam0g \
        libsmartcols1 libuuid1 libzstd1 mount util-linux util-linux-extra zlib1g \
    && rm -rf /var/lib/apt/lists/*

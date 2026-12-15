import { execFileSync } from "node:child_process";
import { createHash } from "node:crypto";
import path from "node:path";
import { fileURLToPath, pathToFileURL } from "node:url";

const root = fileURLToPath(new URL("../", import.meta.url));
export const edgeRuntimeImage = `koyane-edge-runtime:${createHash("sha256").update(root).digest("hex").slice(0, 12)}`;

if (process.argv[1] && pathToFileURL(path.resolve(process.argv[1])).href === import.meta.url) {
  execFileSync(
    "docker",
    [
      "build",
      "--pull",
      "--no-cache",
      "--tag",
      edgeRuntimeImage,
      "--file",
      path.join(root, "scripts/edge-runtime.Dockerfile"),
      path.join(root, "scripts"),
    ],
    { stdio: "inherit" },
  );
}

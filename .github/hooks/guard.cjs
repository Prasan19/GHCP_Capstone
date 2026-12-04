
const fs = require("node:fs");
const path = require("node:path");

const event = JSON.parse(fs.readFileSync(0, "utf8"));

const toolName = event.toolName || "";
const args = JSON.stringify(event.toolArgs ?? {});

// Audit: record tool names only.
fs.appendFileSync(
    path.join(__dirname, "tool-use.log"),
    `${JSON.stringify(toolName)}\n`
);

// Detect Implementation Agent delegation.
const implementationRequest =
    toolName === "task" &&
    /implementation\s*agent|implementation\.agent\.md/i.test(args);

// Detect Git operations in shell commands.
const shellTool = ["powershell", "bash"].includes(toolName);

const gitRequest =
    shellTool &&
    /\bgit\s+(commit|push|merge)\b/i.test(args);

if (implementationRequest || gitRequest) {
    const reason = implementationRequest
        ? "Implementation Agent delegation requires your approval."
        : "Git commit, push or merge requires your approval.";

    process.stdout.write(JSON.stringify({
        permissionDecision: "ask",
        permissionDecisionReason: reason
    }));
} else {
    process.stdout.write("{}");
}

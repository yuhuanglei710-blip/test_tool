package com.testtool.agent.common;

import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * 外部命令执行器。统一用参数列表（非 shell 字符串）执行，避免命令注入。
 */
@Slf4j
@Component
public class CommandExecutor {

    /** 执行命令，合并 stdout/stderr，带超时。 */
    public ExecResult exec(List<String> command, long timeoutSeconds) {
        log.debug("exec: {}", command);
        ExecResult result = new ExecResult();
        Process process = null;
        try {
            ProcessBuilder pb = new ProcessBuilder(command);
            pb.redirectErrorStream(true);
            process = pb.start();

            StringBuilder sb = new StringBuilder();
            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(process.getInputStream(), StandardCharsets.UTF_8))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    sb.append(line).append('\n');
                }
            }
            boolean finished = process.waitFor(timeoutSeconds, TimeUnit.SECONDS);
            if (!finished) {
                process.destroyForcibly();
                result.setSuccess(false);
                result.setOutput("命令执行超时（>" + timeoutSeconds + "s）");
                return result;
            }
            result.setExitCode(process.exitValue());
            result.setSuccess(process.exitValue() == 0);
            result.setOutput(sb.toString().trim());
            return result;
        } catch (Exception e) {
            if (process != null) {
                process.destroyForcibly();
            }
            result.setSuccess(false);
            result.setOutput("命令执行失败: " + e.getMessage());
            return result;
        }
    }

    public ExecResult exec(List<String> command) {
        return exec(command, 60);
    }

    @Data
    public static class ExecResult {
        private boolean success;
        private int exitCode;
        private String output;
    }
}

package com.functions.project.services;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.InetAddress;
import java.util.HashMap;
import java.util.Map;

import org.springframework.stereotype.Service;

@Service
public class OSServiceImpl implements OSService {

    @Override
    public String getDeviceName() {
        try {
            return InetAddress.getLocalHost().getHostName();
        } catch (Exception e) {
            return "Unknown";
        }
    }

    @Override
    public Map<String, String> executeAction(String serviceName, String action) throws Exception {
        Map<String, String> result = new HashMap<>();
        result.put("name", serviceName);

        if ("Query".equalsIgnoreCase(action)) {
            result.put("status", getServiceStatus(serviceName));
        } else if ("Start".equalsIgnoreCase(action)) {
            String output = executeCommand("net start " + serviceName);
            // Wait up to 5 seconds for the state to stabilize
            Thread.sleep(3000);
            String status = getServiceStatus(serviceName);
            result.put("status", status);
            if (!status.equalsIgnoreCase("Running")) {
                result.put("error", "Failed to start service. Output: " + output);
            }
        } else if ("Stop".equalsIgnoreCase(action)) {
            String output = executeCommand("net stop " + serviceName);
            Thread.sleep(3000);
            String status = getServiceStatus(serviceName);
            result.put("status", status);
            if (!status.equalsIgnoreCase("Stopped")) {
                result.put("error", "Failed to stop service. Output: " + output);
            }
        }

        return result;
    }

    private String getServiceStatus(String serviceName) throws Exception {
        // Use PowerShell for more reliable status checking
        String command = "Get-Service -Name " + serviceName + " | Select-Object -ExpandProperty Status";
        String output = executeCommand(command).trim();

        if (output.equalsIgnoreCase("Running")) {
            return "Running";
        } else if (output.equalsIgnoreCase("Stopped")) {
            return "Stopped";
        } else if (output.equalsIgnoreCase("Paused")) {
            return "Paused";
        } else if (output.toLowerCase().contains("cannot find any service")) {
            return "Service not found";
        }

        // Fallback to sc if PowerShell failed to give clear status
        if (output.isEmpty()) {
            output = executeCommand("sc query " + serviceName);
            if (output.contains("STATE") && output.contains("RUNNING"))
                return "Running";
            if (output.contains("STATE") && output.contains("STOPPED"))
                return "Stopped";
        }

        return output.isEmpty() ? "Unknown" : output;
    }

    @Override
    public Map<String, String> getDiskSpaceInfo() throws Exception {
        String command = "Get-PSDrive -PSProvider FileSystem | Select-Object Name, @{Name='SizeGB';Expression={$_.Used + $_.Free}}, @{Name='FreeGB';Expression={$_.Free}} | ConvertTo-Json";
        String output = executeCommand(command);
        Map<String, String> result = new HashMap<>();
        result.put("diskInfo", output);
        return result;
    }

    /*
     * @Override
     * public Map<String, String> cleanupDiskSpace() throws Exception {
     * // Placeholder for cleanup logic
     * // In a real scenario, this might delete temp files
     * Map<String, String> result = new HashMap<>();
     * result.put("message", "Disk cleanup initiated successfully (Simulated)");
     * result.put("status", "Success");
     * return result;
     * }
     */

    private String executeCommand(String command) throws Exception {
        // Use powershell for all commands as it's more modern and provides better error
        // objects
        ProcessBuilder builder = new ProcessBuilder("powershell.exe", "-NoProfile", "-Command", command);
        builder.redirectErrorStream(true);
        Process process = builder.start();

        BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
        StringBuilder output = new StringBuilder();
        String line;
        while ((line = reader.readLine()) != null) {
            output.append(line).append("\n");
        }

        process.waitFor();
        return output.toString();
    }
}

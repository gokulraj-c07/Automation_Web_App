package com.functions.project.services;

import java.util.Map;

public interface OSService {
    String getDeviceName();

    Map<String, String> executeAction(String serviceName, String action) throws Exception;

    Map<String, String> getDiskSpaceInfo() throws Exception;
    // Map<String, String> cleanupDiskSpace() throws Exception;
}

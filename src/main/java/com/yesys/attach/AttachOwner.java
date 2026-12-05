package com.yesys.attach;

import jakarta.servlet.http.HttpServletRequest;

/** Validate the owning record before resolving its attachment parent key. */
public interface AttachOwner {
    String menu();
    String parentTable();
    String parentId(String key, String subKey, HttpServletRequest request);
}
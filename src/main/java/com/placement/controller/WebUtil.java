package com.placement.controller;

import java.io.IOException;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;


public final class WebUtil {
    private WebUtil() {}


    public static String esc(Object o) {
        if (o == null) return "";
        return o.toString().replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
                .replace("\"", "&quot;").replace("'", "&#39;");
    }

    public static void forward(HttpServletRequest req, HttpServletResponse resp, String view)
            throws ServletException, IOException {
        req.getRequestDispatcher("/WEB-INF/views/" + view + ".jsp").forward(req, resp);
    }

    public static void success(HttpServletRequest req, String msg) { req.getSession().setAttribute("flashMsg", msg); }
    public static void error(HttpServletRequest req, String msg) { req.getSession().setAttribute("flashErr", msg); }

    public static int intParam(HttpServletRequest req, String name, int def) {
        try { return Integer.parseInt(req.getParameter(name)); } catch (NumberFormatException e) { return def; }
    }

    public static double doubleParam(HttpServletRequest req, String name, double def) {
        try { return Double.parseDouble(req.getParameter(name)); } catch (NumberFormatException | NullPointerException e) { return def; }
    }
}

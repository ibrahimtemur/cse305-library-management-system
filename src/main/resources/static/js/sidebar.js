/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: Offline vanilla JS toggle for the librarian mobile sidebar drawer below 1024px (T-006-6, ACT-S2-02).
 */
(function () {
    "use strict";

    function initSidebarDrawer() {
        var toggleBtn = document.getElementById("sidebar-toggle");
        var closeBtn = document.getElementById("sidebar-close");
        var sidebar = document.getElementById("librarian-sidebar");
        var backdrop = document.getElementById("sidebar-backdrop");

        if (!toggleBtn || !sidebar || !backdrop) {
            return;
        }

        function setOpen(open) {
            sidebar.classList.toggle("is-open", open);
            backdrop.hidden = !open;
            toggleBtn.setAttribute("aria-expanded", open ? "true" : "false");
            document.body.classList.toggle("sidebar-drawer-open", open);
        }

        toggleBtn.addEventListener("click", function () {
            setOpen(!sidebar.classList.contains("is-open"));
        });

        if (closeBtn) {
            closeBtn.addEventListener("click", function () {
                setOpen(false);
            });
        }

        backdrop.addEventListener("click", function () {
            setOpen(false);
        });

        document.addEventListener("keydown", function (event) {
            if (event.key === "Escape" && sidebar.classList.contains("is-open")) {
                setOpen(false);
                toggleBtn.focus();
            }
        });
    }

    if (document.readyState === "loading") {
        document.addEventListener("DOMContentLoaded", initSidebarDrawer);
    } else {
        initSidebarDrawer();
    }
})();

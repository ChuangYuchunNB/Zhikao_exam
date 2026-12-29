/* ============================================================
   智考在线考试系统 - 前台交互脚本
   包含：提示自动隐藏、用户菜单、确认弹窗、轻提示
   ============================================================ */
(function () {
    'use strict';

    var ctx = document.body.getAttribute('data-ctx') || '';
    window.ZK_CTX = ctx;

    // 1. 顶部提示条自动隐藏
    var flash = document.getElementById('flash');
    if (flash) {
        setTimeout(function () {
            flash.style.transition = 'opacity .35s, transform .35s';
            flash.style.opacity = '0';
            flash.style.transform = 'translate(-50%, -12px)';
            setTimeout(function () { flash.remove(); }, 380);
        }, 3600);
    }

    // 2. 用户菜单（触屏点击切换）
    var userMenu = document.querySelector('.user-menu');
    if (userMenu) {
        var trigger = userMenu.querySelector('.user-trigger');
        if (trigger) {
            trigger.addEventListener('click', function (e) {
                e.preventDefault();
                userMenu.classList.toggle('open');
            });
        }
        document.addEventListener('click', function (e) {
            if (!userMenu.contains(e.target)) {
                userMenu.classList.remove('open');
            }
        });
    }

    // 3. 带 data-confirm 的表单提交前二次确认
    document.querySelectorAll('form[data-confirm]').forEach(function (form) {
        form.addEventListener('submit', function (e) {
            if (!window.confirm(form.getAttribute('data-confirm'))) {
                e.preventDefault();
            }
        });
    });

    // 4. 轻提示
    window.zkToast = function (text, isError) {
        var el = document.createElement('div');
        el.className = 'flash' + (isError ? ' error' : '');
        el.textContent = text;
        document.body.appendChild(el);
        setTimeout(function () {
            el.style.transition = 'opacity .3s';
            el.style.opacity = '0';
            setTimeout(function () { el.remove(); }, 320);
        }, 2400);
    };
})();

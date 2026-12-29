/* ============================================================
   智考在线考试系统 - 在线答题页脚本
   功能：倒计时与超时自动交卷、答题卡与进度联动、每 30 秒自动保存、
        切屏/失焦/复制/粘贴/右键等异常行为采集并上报风控
   ============================================================ */
(function () {
    'use strict';

    var cfg = window.ZK_EXAM || {};
    var ctx = cfg.ctx || '';
    var recordId = cfg.recordId;
    var remain = Number(cfg.remainSeconds) || 0;
    var switchCount = Number(cfg.switchCount) || 0;
    var awaySeconds = Number(cfg.awaySeconds) || 0;

    var timerEl = document.getElementById('timer');
    var timerBox = document.getElementById('timerBox');
    var form = document.getElementById('submitForm');
    var answersInput = document.getElementById('answersInput');
    var autoInput = document.getElementById('autoInput');
    var submitting = false;
    var finished = false;

    // ---------------- 作答采集与进度渲染 ----------------
    function collect() {
        var answers = {};
        document.querySelectorAll('.q-card').forEach(function (card) {
            var qid = card.getAttribute('data-qid');
            var type = card.getAttribute('data-type');
            var val = '';
            if (type === '1' || type === '2' || type === '3') {
                var checked = card.querySelectorAll('input[type=radio]:checked, input[type=checkbox]:checked');
                var arr = [];
                checked.forEach(function (el) { arr.push(el.value); });
                if (type === '2') {
                    arr.sort();
                    val = arr.join('');
                } else {
                    val = arr.length ? arr[0] : '';
                }
            } else {
                var input = card.querySelector('input[type=text], textarea');
                val = input ? input.value.trim() : '';
            }
            if (val !== '') {
                answers[qid] = val;
            }
        });
        return answers;
    }

    function refreshProgress() {
        var cards = document.querySelectorAll('.q-card');
        var answers = collect();
        var done = 0;
        cards.forEach(function (card) {
            var qid = card.getAttribute('data-qid');
            var isDone = Object.prototype.hasOwnProperty.call(answers, qid);
            if (isDone) { done++; }
            card.classList.toggle('answered', isDone);
            var stateEl = document.getElementById('state_' + qid);
            if (stateEl) { stateEl.textContent = isDone ? '✓ 已作答' : ''; }
            var noEl = document.querySelector('.sheet-no[data-qid="' + qid + '"]');
            if (noEl) { noEl.classList.toggle('done', isDone); }
        });
        var doneEl = document.getElementById('doneCount');
        if (doneEl) { doneEl.textContent = done; }
        var bar = document.getElementById('progressBar');
        if (bar && cards.length) {
            bar.style.width = Math.round(done / cards.length * 100) + '%';
        }
        return answers;
    }

    function setSaveStatus(text) {
        var el = document.getElementById('saveStatus');
        if (el) { el.textContent = text; }
    }

    // ---------------- 自动保存 ----------------
    function save(manual) {
        if (finished || submitting) { return; }
        var answers = refreshProgress();
        var params = new URLSearchParams();
        params.append('id', recordId);
        params.append('answers', JSON.stringify(answers));
        fetch(ctx + '/exam/save', {
            method: 'POST',
            headers: {
                'Content-Type': 'application/x-www-form-urlencoded;charset=UTF-8',
                'X-Requested-With': 'XMLHttpRequest'
            },
            body: params.toString()
        }).then(function (res) { return res.json(); }).then(function (json) {
            if (json.code === 0) {
                var at = (json.data && json.data.savedAt) || '';
                setSaveStatus('进度已保存 ' + at);
                if (manual && window.zkToast) { window.zkToast('作答进度已保存', false); }
            } else if (json.code === 410) {
                finished = true;
                alert(json.msg || '考试时间已到，系统已自动交卷');
                window.location.href = ctx + '/exam/result?id=' + recordId;
            } else {
                setSaveStatus('保存失败：' + (json.msg || '请稍后重试'));
                if (manual && window.zkToast) { window.zkToast(json.msg || '保存失败', true); }
            }
        }).catch(function () {
            setSaveStatus('网络异常，稍后自动重试');
        });
    }

    // ---------------- 交卷 ----------------
    function submit(auto) {
        if (submitting || finished) { return; }
        var answers = refreshProgress();
        if (!auto) {
            var total = document.querySelectorAll('.q-card').length;
            var done = Object.keys(answers).length;
            var msg = done < total
                ? '还有 ' + (total - done) + ' 题未作答，确定要交卷吗？交卷后不可修改。'
                : '确定要交卷吗？交卷后不可修改。';
            if (!window.confirm(msg)) { return; }
        }
        submitting = true;
        answersInput.value = JSON.stringify(answers);
        autoInput.value = auto ? '1' : '0';
        form.submit();
    }

    // ---------------- 倒计时 ----------------
    function pad(n) { return n < 10 ? '0' + n : '' + n; }

    function renderTimer() {
        var s = Math.max(0, Math.floor(remain));
        var h = Math.floor(s / 3600);
        var m = Math.floor((s % 3600) / 60);
        var sec = s % 60;
        timerEl.textContent = (h > 0 ? pad(h) + ':' : '') + pad(m) + ':' + pad(sec);
        timerBox.classList.toggle('warn', s <= 300 && s > 60);
        timerBox.classList.toggle('danger', s <= 60);
        if (s <= 0) {
            timeoutSubmit();
        }
    }

    function timeoutSubmit() {
        if (finished) { return; }
        finished = true;
        alert('考试时间已到，系统将自动交卷。');
        var answers = collect();
        answersInput.value = JSON.stringify(answers);
        autoInput.value = '1';
        submitting = true;
        form.submit();
    }

    var lastTick = Date.now();
    setInterval(function () {
        if (finished) { return; }
        var now = Date.now();
        var delta = (now - lastTick) / 1000;
        lastTick = now;
        if (document.hidden) {
            awaySeconds += delta;
        }
        remain = Math.max(0, remain - delta);
        renderTimer();
    }, 1000);
    renderTimer();

    // ---------------- 异常行为采集 ----------------
    var riskAlert = document.getElementById('riskAlert');
    var riskText = document.getElementById('riskText');
    var switchEl = document.getElementById('switchCount');
    var awayEl = document.getElementById('awayTime');

    function report(type, detail) {
        if (finished || submitting) { return; }
        var params = new URLSearchParams();
        params.append('id', recordId);
        params.append('type', type);
        params.append('detail', detail || '');
        params.append('awaySeconds', Math.round(awaySeconds));
        fetch(ctx + '/exam/behavior', {
            method: 'POST',
            headers: {
                'Content-Type': 'application/x-www-form-urlencoded;charset=UTF-8',
                'X-Requested-With': 'XMLHttpRequest'
            },
            body: params.toString()
        }).then(function (res) { return res.json(); }).then(function (json) {
            if (json.code !== 0) { return; }
            var d = json.data || {};
            if (d.switchCount !== undefined) { switchCount = d.switchCount; }
            if (switchEl) { switchEl.textContent = switchCount; }
            if (awayEl) { awayEl.textContent = Math.round(awaySeconds); }
            if (riskAlert) {
                riskAlert.classList.toggle('warn', d.riskLevel === 'WARN');
                riskAlert.classList.toggle('high', d.riskLevel === 'HIGH');
                if (riskText) {
                    if (d.riskLevel === 'HIGH') {
                        riskText.textContent = '高风险：切屏次数已超过上限，系统正在自动交卷';
                    } else if (d.riskLevel === 'WARN') {
                        riskText.textContent = '警告：请勿离开答题页面，再次切屏将自动交卷';
                    } else {
                        riskText.textContent = '页面行为监测中，请诚信作答';
                    }
                }
            }
            if (d.autoSubmitted) {
                finished = true;
                alert(json.msg || '切屏次数超过上限，系统已自动交卷');
                window.location.href = ctx + '/exam/result?id=' + recordId;
            } else if (d.riskLevel === 'WARN' && window.zkToast) {
                window.zkToast('检测到异常操作（' + (type === 'SWITCH' ? '切屏' : '离开页面') + '），已记录并警告', true);
            }
        }).catch(function () { /* 上报失败不影响作答 */ });
    }

    // 1) 切屏：页面隐藏（切换标签页、最小化浏览器）
    document.addEventListener('visibilitychange', function () {
        if (document.hidden) {
            report('SWITCH', '答题过程中切换到其他标签页或窗口');
        }
    });
    // 2) 窗口失焦：延迟 180ms 判定，若随即触发页面隐藏则归并为切屏，避免重复记录
    var blurTimer = null;
    window.addEventListener('blur', function () {
        clearTimeout(blurTimer);
        blurTimer = setTimeout(function () {
            if (!document.hidden) {
                report('BLUR', '浏览器窗口失去焦点');
            }
        }, 180);
    });
    window.addEventListener('focus', function () {
        clearTimeout(blurTimer);
    });
    // 3) 右键、复制、粘贴
    document.addEventListener('contextmenu', function (e) {
        e.preventDefault();
        report('CONTEXT', '尝试使用鼠标右键菜单');
    });
    document.addEventListener('copy', function () {
        report('COPY', '尝试复制题目内容');
    });
    document.addEventListener('paste', function () {
        report('PASTE', '尝试粘贴外部文本');
    });

    // ---------------- 事件绑定 ----------------
    document.addEventListener('input', function (e) {
        if (e.target.closest && e.target.closest('.q-card')) { refreshProgress(); }
    });
    document.addEventListener('change', function (e) {
        if (e.target.closest && e.target.closest('.q-card')) { refreshProgress(); }
    });
    var saveBtn = document.getElementById('saveBtn');
    if (saveBtn) {
        saveBtn.addEventListener('click', function () { save(true); });
    }
    ['submitBtn', 'submitBtn2', 'submitBtn3'].forEach(function (id) {
        var el = document.getElementById(id);
        if (el) {
            el.addEventListener('click', function () { submit(false); });
        }
    });
    window.addEventListener('beforeunload', function (e) {
        if (!submitting && !finished) {
            e.preventDefault();
            e.returnValue = '';
        }
    });

    // 每 30 秒自动保存一次作答进度
    setInterval(function () { save(false); }, 30000);
    refreshProgress();
    setSaveStatus('已开启自动保存（每 30 秒）');
})();

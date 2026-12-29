/* ============================================================
   智考在线考试系统 - 后台脚本
   包含：数据看板 Canvas 图表、管理弹窗、题库动态选项表单、组卷交互
   ============================================================ */
(function () {
    'use strict';

    var ctx = document.body.getAttribute('data-ctx') || '';
    var PALETTE = ['#2f54eb', '#6a85ff', '#f59f2b', '#16a34a', '#7c5cf0', '#38bdf8', '#e5484d', '#94a3b8'];
    var COLORS = {
        blue: ['#4c6fff', '#2f54eb'],
        green: ['#34c46f', '#16a34a'],
        orange: ['#ffb54d', '#f59f2b'],
        purple: ['#9b82ff', '#7c5cf0'],
        red: ['#f26b6f', '#e5484d']
    };

    // ---------------- Canvas 图表 ----------------
    var subjectCanvas = document.getElementById('chartSubject');
    if (subjectCanvas) {
        fetch(ctx + '/admin/stats', { headers: { 'X-Requested-With': 'XMLHttpRequest' } })
            .then(function (res) { return res.json(); })
            .then(function (json) {
                if (json.code !== 0 || !json.data) { return; }
                var data = json.data;
                drawDoughnut(document.getElementById('chartSubject'), data.subjectStats || [], '题量分布', PALETTE);
                if (document.getElementById('chartTrend')) { drawTrend(document.getElementById('chartTrend'), data.trend || []); }
                if (document.getElementById('chartRisk')) { drawDoughnut(document.getElementById('chartRisk'), data.riskStats || [], '答卷数', ['#16a34a', '#f59f2b', '#e5484d']); }
                if (document.getElementById('chartScore')) { drawBars(document.getElementById('chartScore'), data.scoreStats || [], '分数段'); }
            })
            .catch(function () { /* 图表加载失败保持空画布 */ });
    }

    function setupCanvas(canvas) {
        var rect = canvas.parentElement.getBoundingClientRect();
        var dpr = window.devicePixelRatio || 1;
        var width = Math.max(rect.width, 260);
        var height = Math.max(rect.height, 200);
        canvas.width = width * dpr;
        canvas.height = height * dpr;
        var g = canvas.getContext('2d');
        g.setTransform(dpr, 0, 0, dpr, 0, 0);
        return { g: g, w: width, h: height };
    }

    function roundRect(g, x, y, w, h, r) {
        r = Math.min(r, Math.abs(w) / 2, Math.abs(h) / 2);
        g.beginPath();
        g.moveTo(x + r, y);
        g.arcTo(x + w, y, x + w, y + h, r);
        g.arcTo(x + w, y + h, x, y + h, r);
        g.arcTo(x, y + h, x, y, r);
        g.arcTo(x, y, x + w, y, r);
        g.closePath();
    }

    function drawDoughnut(canvas, list, centerLabel, colors) {
        if (!canvas) { return; }
        var c = setupCanvas(canvas);
        var g = c.g, w = c.w, h = c.h;
        g.clearRect(0, 0, w, h);
        var total = 0;
        list.forEach(function (item) { total += Number(item.value) || 0; });
        var cx = Math.min(h * 0.5 + 4, w * 0.32);
        var cy = h / 2;
        var outer = Math.min(h * 0.4, 88);
        var inner = outer * 0.62;
        if (total === 0) {
            g.fillStyle = '#9aa7c0';
            g.font = '13px "Microsoft YaHei", sans-serif';
            g.textAlign = 'center';
            g.fillText('暂无数据', w / 2, h / 2);
            return;
        }
        var start = -Math.PI / 2;
        list.forEach(function (item, i) {
            var value = Number(item.value) || 0;
            if (value <= 0) { return; }
            var angle = value / total * Math.PI * 2;
            g.beginPath();
            g.moveTo(cx, cy);
            g.arc(cx, cy, outer, start, start + angle);
            g.closePath();
            g.fillStyle = colors[i % colors.length];
            g.fill();
            g.strokeStyle = '#fff';
            g.lineWidth = 2;
            g.stroke();
            start += angle;
        });
        g.beginPath();
        g.arc(cx, cy, inner, 0, Math.PI * 2);
        g.fillStyle = '#fff';
        g.fill();
        g.fillStyle = '#111a33';
        g.font = 'bold 22px "Microsoft YaHei", sans-serif';
        g.textAlign = 'center';
        g.textBaseline = 'middle';
        g.fillText(String(total), cx, cy - 7);
        g.fillStyle = '#7c8aa5';
        g.font = '11px "Microsoft YaHei", sans-serif';
        g.fillText(centerLabel, cx, cy + 14);

        var lx = Math.max(cx + outer + 22, w * 0.54);
        var ly = Math.max(20, (h - list.length * 26) / 2);
        g.textAlign = 'left';
        g.textBaseline = 'middle';
        g.font = '12px "Microsoft YaHei", sans-serif';
        list.forEach(function (item, i) {
            if (ly > h - 8) { return; }
            g.fillStyle = colors[i % colors.length];
            roundRect(g, lx, ly - 5, 10, 10, 3);
            g.fill();
            g.fillStyle = '#3d4a66';
            var name = item.name || '未分类';
            var value = Number(item.value) || 0;
            g.fillText(name + '  ' + value, lx + 17, ly);
            ly += Math.min(26, (h - 20) / list.length);
        });
    }

    function drawBars(canvas, list, unit) {
        if (!canvas) { return; }
        var c = setupCanvas(canvas);
        var g = c.g, w = c.w, h = c.h;
        g.clearRect(0, 0, w, h);
        var pad = { top: 26, right: 18, bottom: 34, left: 36 };
        var chartW = w - pad.left - pad.right;
        var chartH = h - pad.top - pad.bottom;
        var max = 0;
        list.forEach(function (item) { max = Math.max(max, Number(item.value) || 0); });
        max = Math.max(max, 4);
        var step = Math.ceil(max / 4);
        g.font = '11px "Microsoft YaHei", sans-serif';
        g.textAlign = 'right';
        g.textBaseline = 'middle';
        for (var i = 0; i <= 4; i++) {
            var val = i * step;
            var y = pad.top + chartH - chartH * (val / (step * 4));
            g.strokeStyle = i === 0 ? '#cfd8ea' : '#eef2f9';
            g.lineWidth = 1;
            g.beginPath();
            g.moveTo(pad.left, y);
            g.lineTo(w - pad.right, y);
            g.stroke();
            g.fillStyle = '#8b98b3';
            g.fillText(String(val), pad.left - 8, y);
        }
        if (!list.length) {
            g.fillStyle = '#9aa7c0';
            g.textAlign = 'center';
            g.fillText('暂无数据', w / 2, h / 2);
            return;
        }
        var slot = chartW / list.length;
        var barW = Math.min(46, slot * 0.5);
        list.forEach(function (item, index) {
            var count = Number(item.value) || 0;
            var barH = chartH * (count / (step * 4));
            var x = pad.left + slot * index + (slot - barW) / 2;
            var y = pad.top + chartH - barH;
            var grad = g.createLinearGradient(0, y, 0, pad.top + chartH);
            grad.addColorStop(0, '#6a85ff');
            grad.addColorStop(1, '#2f54eb');
            g.fillStyle = grad;
            roundRect(g, x, y, barW, Math.max(barH, 2), 8);
            g.fill();
            if (count > 0) {
                g.fillStyle = '#1d39c4';
                g.font = 'bold 12px "Microsoft YaHei", sans-serif';
                g.textAlign = 'center';
                g.textBaseline = 'bottom';
                g.fillText(String(count), x + barW / 2, y - 4);
            }
            g.fillStyle = '#5b6985';
            g.font = '12px "Microsoft YaHei", sans-serif';
            g.textAlign = 'center';
            g.textBaseline = 'top';
            g.fillText(item.name || '', x + barW / 2, pad.top + chartH + 10);
        });
    }

    function drawTrend(canvas, list) {
        if (!canvas) { return; }
        var c = setupCanvas(canvas);
        var g = c.g, w = c.w, h = c.h;
        g.clearRect(0, 0, w, h);
        var pad = { top: 28, right: 38, bottom: 34, left: 36 };
        var chartW = w - pad.left - pad.right;
        var chartH = h - pad.top - pad.bottom;
        var max = 0;
        list.forEach(function (item) { max = Math.max(max, Number(item.count) || 0); });
        max = Math.max(max, 4);
        var step = Math.ceil(max / 4);

        g.font = '11px "Microsoft YaHei", sans-serif';
        g.textBaseline = 'middle';
        for (var i = 0; i <= 4; i++) {
            var val = i * step;
            var y = pad.top + chartH - chartH * (i / 4);
            g.strokeStyle = i === 0 ? '#cfd8ea' : '#eef2f9';
            g.lineWidth = 1;
            g.beginPath();
            g.moveTo(pad.left, y);
            g.lineTo(w - pad.right, y);
            g.stroke();
            g.fillStyle = '#8b98b3';
            g.textAlign = 'right';
            g.fillText(String(val), pad.left - 8, y);
            g.textAlign = 'left';
            g.fillStyle = '#d98a1a';
            g.fillText(String(i * 25), w - pad.right + 8, y);
        }
        if (!list.length) {
            g.fillStyle = '#9aa7c0';
            g.textAlign = 'center';
            g.fillText('暂无数据', w / 2, h / 2);
            return;
        }
        var slot = chartW / list.length;
        var barW = Math.min(30, slot * 0.42);
        var linePoints = [];
        list.forEach(function (item, index) {
            var count = Number(item.count) || 0;
            var barH = chartH * (count / (step * 4));
            var x = pad.left + slot * index + (slot - barW) / 2;
            var y = pad.top + chartH - barH;
            var grad = g.createLinearGradient(0, y, 0, pad.top + chartH);
            grad.addColorStop(0, '#6a85ff');
            grad.addColorStop(1, '#2f54eb');
            g.fillStyle = grad;
            roundRect(g, x, y, barW, Math.max(barH, 2), 7);
            g.fill();
            if (count > 0) {
                g.fillStyle = '#1d39c4';
                g.font = 'bold 11.5px "Microsoft YaHei", sans-serif';
                g.textAlign = 'center';
                g.textBaseline = 'bottom';
                g.fillText(String(count), x + barW / 2, y - 4);
            }
            g.fillStyle = '#5b6985';
            g.font = '11.5px "Microsoft YaHei", sans-serif';
            g.textAlign = 'center';
            g.textBaseline = 'top';
            g.fillText(item.statDate || '', x + barW / 2, pad.top + chartH + 10);

            var avg = Number(item.avgScore) || 0;
            var px = pad.left + slot * index + slot / 2;
            var py = pad.top + chartH - chartH * (Math.min(avg, 100) / 100);
            linePoints.push({ x: px, y: py, avg: avg, count: count });
        });
        // 平均分折线（次坐标轴 0~100）
        if (linePoints.length > 1) {
            g.beginPath();
            linePoints.forEach(function (p, idx) {
                if (idx === 0) { g.moveTo(p.x, p.y); } else { g.lineTo(p.x, p.y); }
            });
            g.strokeStyle = '#f59f2b';
            g.lineWidth = 2;
            g.stroke();
        }
        linePoints.forEach(function (p) {
            if (p.count > 0) {
                g.beginPath();
                g.arc(p.x, p.y, 4, 0, Math.PI * 2);
                g.fillStyle = '#fff';
                g.fill();
                g.strokeStyle = '#f59f2b';
                g.lineWidth = 2;
                g.stroke();
            }
        });
    }

    // ---------------- 弹窗通用 ----------------
    function openDialog(id) {
        var dialog = document.getElementById(id);
        if (dialog) { dialog.showModal(); }
    }

    document.querySelectorAll('[data-close]').forEach(function (btn) {
        btn.addEventListener('click', function () {
            var dialog = btn.closest('dialog');
            if (dialog) { dialog.close(); }
        });
    });
    document.querySelectorAll('dialog.modal').forEach(function (dialog) {
        dialog.addEventListener('click', function (e) {
            if (e.target === dialog) { dialog.close(); }
        });
    });

    document.querySelectorAll('[data-modal]').forEach(function (btn) {
        btn.addEventListener('click', function () {
            var type = btn.getAttribute('data-modal');
            var edit = btn.getAttribute('data-id') !== null && btn.getAttribute('data-id') !== '';
            if (type === 'user') { openUserDialog(btn, edit); }
            else if (type === 'subject') { openSubjectDialog(btn, edit); }
            else if (type === 'question') { openQuestionDialog(btn, edit); }
            else if (type === 'notice') { openNoticeDialog(btn, edit); }
        });
    });

    // ---------------- 用户弹窗 ----------------
    function openUserDialog(btn, edit) {
        var dialog = document.getElementById('userDialog');
        if (!dialog) { return; }
        dialog.querySelector('.modal-title').textContent = edit ? '编辑用户' : '新增用户';
        dialog.querySelector('#userAction').value = edit ? 'edit' : 'add';
        dialog.querySelector('#userId').value = edit ? btn.getAttribute('data-id') : '';
        var uname = dialog.querySelector('[name=username]');
        uname.value = edit ? (btn.getAttribute('data-username') || '') : '';
        uname.readOnly = edit;
        dialog.querySelector('[name=realName]').value = edit ? (btn.getAttribute('data-realname') || '') : '';
        dialog.querySelector('[name=role]').value = btn.getAttribute('data-role') || 'STUDENT';
        dialog.querySelector('[name=studentNo]').value = btn.getAttribute('data-studentno') || '';
        dialog.querySelector('[name=college]').value = btn.getAttribute('data-college') || '';
        dialog.querySelector('[name=major]').value = btn.getAttribute('data-major') || '';
        dialog.querySelector('[name=phone]').value = btn.getAttribute('data-phone') || '';
        dialog.querySelector('[name=email]').value = btn.getAttribute('data-email') || '';
        dialog.querySelector('[name=password]').value = '';
        var pwdRow = dialog.querySelector('#userPwdRow');
        if (pwdRow) { pwdRow.classList.toggle('hidden', edit); }
        dialog.showModal();
    }

    // ---------------- 科目弹窗 ----------------
    function openSubjectDialog(btn, edit) {
        var dialog = document.getElementById('subjectDialog');
        if (!dialog) { return; }
        dialog.querySelector('.modal-title').textContent = edit ? '编辑科目' : '新增科目';
        dialog.querySelector('[name=id]').value = edit ? btn.getAttribute('data-id') : '';
        dialog.querySelector('[name=name]').value = edit ? (btn.getAttribute('data-name') || '') : '';
        dialog.querySelector('[name=icon]').value = edit ? (btn.getAttribute('data-icon') || '📘') : '📘';
        dialog.querySelector('[name=description]').value = edit ? (btn.getAttribute('data-description') || '') : '';
        dialog.querySelector('[name=sortOrder]').value = edit ? (btn.getAttribute('data-sort') || '0') : '0';
        dialog.querySelector('[name=status]').value = edit ? (btn.getAttribute('data-status') || '1') : '1';
        dialog.showModal();
    }

    // ---------------- 公告弹窗 ----------------
    function openNoticeDialog(btn, edit) {
        var dialog = document.getElementById('noticeDialog');
        if (!dialog) { return; }
        dialog.querySelector('.modal-title').textContent = edit ? '编辑公告' : '发布公告';
        dialog.querySelector('[name=id]').value = edit ? btn.getAttribute('data-id') : '';
        dialog.querySelector('[name=title]').value = edit ? (btn.getAttribute('data-title') || '') : '';
        dialog.querySelector('[name=category]').value = btn.getAttribute('data-category') || '考试安排';
        dialog.querySelector('[name=content]').value = edit ? (btn.getAttribute('data-content') || '') : '';
        dialog.querySelector('[name=top]').value = edit ? (btn.getAttribute('data-top') || '0') : '0';
        dialog.querySelector('[name=status]').value = edit ? (btn.getAttribute('data-status') || '1') : '1';
        dialog.showModal();
    }

    // ---------------- 题目弹窗与动态选项 ----------------
    var qDialog = document.getElementById('questionDialog');
    var qTypeSel = document.getElementById('qType');
    var optBlock = document.getElementById('optionBlock');
    var optRows = document.getElementById('optionRows');
    var answerInput = document.getElementById('qAnswer');
    var answerHint = document.getElementById('answerHint');

    function optKey(i) {
        return String.fromCharCode(65 + i);
    }

    function updateOptKeys() {
        if (!optRows) { return; }
        optRows.querySelectorAll('.opt-row').forEach(function (row, i) {
            row.querySelector('.opt-key').textContent = optKey(i);
        });
    }

    function addOptionRow(value) {
        if (!optRows) { return; }
        var row = document.createElement('div');
        row.className = 'opt-row';
        var key = document.createElement('span');
        key.className = 'opt-key';
        key.textContent = 'A';
        var input = document.createElement('input');
        input.type = 'text';
        input.name = 'option';
        input.maxLength = 200;
        input.placeholder = '请输入选项内容';
        input.value = value || '';
        var del = document.createElement('button');
        del.type = 'button';
        del.className = 'del-opt';
        del.textContent = '×';
        del.title = '删除该选项';
        del.addEventListener('click', function () {
            if (optRows.querySelectorAll('.opt-row').length <= 2) {
                alert('选择题至少需要保留 2 个选项');
                return;
            }
            row.remove();
            updateOptKeys();
        });
        row.appendChild(key);
        row.appendChild(input);
        row.appendChild(del);
        optRows.appendChild(row);
        updateOptKeys();
    }

    function renderOptions(list) {
        if (!optRows) { return; }
        optRows.innerHTML = '';
        (list && list.length ? list : ['', '', '', '']).forEach(function (v) { addOptionRow(v); });
    }

    function syncQuestionType() {
        if (!qTypeSel) { return; }
        var type = qTypeSel.value;
        var choice = type === '1' || type === '2';
        if (optBlock) { optBlock.classList.toggle('hidden', !choice); }
        if (answerHint) {
            if (type === '1') { answerHint.textContent = '填写正确选项字母，如 B；选项列表中的字母由系统自动编号。'; }
            else if (type === '2') { answerHint.textContent = '填写全部正确选项字母，如 ACD（至少两个）。'; }
            else if (type === '3') { answerHint.textContent = '判断题答案只能填写“对”或“错”。'; }
            else if (type === '4') { answerHint.textContent = '填写标准答案文本，判分时忽略大小写与空白。'; }
            else { answerHint.textContent = '填写参考答案要点，交卷后由教师人工阅卷评分。'; }
        }
        if (answerInput) {
            answerInput.placeholder = type === '3' ? '对 / 错' : (type === '1' ? '如：B' : (type === '2' ? '如：ACD' : '请输入参考答案'));
        }
    }

    if (qTypeSel) {
        qTypeSel.addEventListener('change', function () {
            syncQuestionType();
            if ((qTypeSel.value === '1' || qTypeSel.value === '2') && optRows && optRows.querySelectorAll('.opt-row').length === 0) {
                renderOptions(['', '', '', '']);
            }
        });
    }
    var addOptBtn = document.getElementById('addOptionBtn');
    if (addOptBtn) {
        addOptBtn.addEventListener('click', function () {
            if (optRows.querySelectorAll('.opt-row').length >= 8) {
                alert('选择题最多 8 个选项');
                return;
            }
            addOptionRow('');
        });
    }

    function openQuestionDialog(btn, edit) {
        if (!qDialog) { return; }
        qDialog.querySelector('.modal-title').textContent = edit ? '编辑题目' : '新增题目';
        qDialog.querySelector('[name=action]').value = 'save';
        qDialog.querySelector('[name=id]').value = edit ? btn.getAttribute('data-id') : '';
        qDialog.querySelector('[name=subjectId]').value = btn.getAttribute('data-subjectid') || '';
        qTypeSel.value = btn.getAttribute('data-type') || '1';
        qDialog.querySelector('[name=difficulty]').value = btn.getAttribute('data-difficulty') || '2';
        qDialog.querySelector('[name=score]').value = btn.getAttribute('data-score') || '5';
        qDialog.querySelector('[name=status]').value = btn.getAttribute('data-status') || '1';
        qDialog.querySelector('[name=content]').value = edit ? (btn.getAttribute('data-content') || '') : '';
        answerInput.value = edit ? (btn.getAttribute('data-answer') || '') : '';
        qDialog.querySelector('[name=analysis]').value = edit ? (btn.getAttribute('data-analysis') || '') : '';
        var opts = [];
        try {
            opts = JSON.parse(btn.getAttribute('data-options') || '[]');
        } catch (e) {
            opts = [];
        }
        if ((qTypeSel.value === '1' || qTypeSel.value === '2') && opts.length === 0) {
            opts = ['', '', '', ''];
        }
        renderOptions(opts);
        syncQuestionType();
        qDialog.showModal();
    }

    // ---------------- 组卷页交互 ----------------
    var examForm = document.getElementById('examForm');
    if (examForm) {
        // 组卷页的复选框与分值输入通过 form="examForm" 属性关联到表单，因此直接在文档范围内查找
        var qBoxes = Array.prototype.slice.call(document.querySelectorAll('input[name=questionId]'));
        var countEl = document.getElementById('selectedCount');
        var totalEl = document.getElementById('totalScore');

        var updateExamSummary = function () {
            var count = 0;
            var total = 0;
            qBoxes.forEach(function (box) {
                var row = box.closest('tr');
                var scoreInput = row ? row.querySelector('.score-input') : null;
                if (box.checked) {
                    count++;
                    total += parseFloat((scoreInput && scoreInput.value) || '0') || 0;
                    if (scoreInput) { scoreInput.disabled = false; }
                } else if (scoreInput) {
                    scoreInput.disabled = true;
                }
                if (row) { row.classList.toggle('picked-row', box.checked); }
            });
            if (countEl) { countEl.textContent = count; }
            if (totalEl) { totalEl.textContent = total.toFixed(1).replace(/\.0$/, ''); }
        };

        document.addEventListener('change', function (e) {
            if (e.target.matches && e.target.matches('input[name=questionId], .score-input')) {
                updateExamSummary();
            }
        });
        document.addEventListener('input', function (e) {
            if (e.target.matches && e.target.matches('.score-input')) {
                updateExamSummary();
            }
        });

        // 随机组卷：清空当前选择，按题型随机抽取指定数量的题目并填入题库建议分值
        var randomBtn = document.getElementById('randomBtn');
        if (randomBtn) {
            randomBtn.addEventListener('click', function () {
                var randType = document.getElementById('randType').value;
                var randCount = parseInt(document.getElementById('randCount').value, 10) || 0;
                if (randCount <= 0) {
                    alert('请填写要抽取的题目数量');
                    return;
                }
                var pool = qBoxes.filter(function (box) {
                    return !randType || box.getAttribute('data-type') === randType;
                });
                if (pool.length === 0) {
                    alert('当前筛选条件下没有可用于组卷的题目');
                    return;
                }
                if (randCount > pool.length) {
                    alert('当前条件下共有 ' + pool.length + ' 道题，已全部抽入试卷');
                    randCount = pool.length;
                }
                if (qBoxes.some(function (b) { return b.checked; }) && !window.confirm('随机组卷将替换当前已选题目，确定继续吗？')) {
                    return;
                }
                qBoxes.forEach(function (box) { box.checked = false; });
                for (var i = pool.length - 1; i > 0; i--) {
                    var j = Math.floor(Math.random() * (i + 1));
                    var tmp = pool[i];
                    pool[i] = pool[j];
                    pool[j] = tmp;
                }
                pool.slice(0, randCount).forEach(function (box) {
                    box.checked = true;
                    var row = box.closest('tr');
                    var scoreInput = row ? row.querySelector('.score-input') : null;
                    if (scoreInput) {
                        scoreInput.value = box.getAttribute('data-score');
                    }
                });
                updateExamSummary();
                if (window.zkToast) {
                    window.zkToast('已随机抽取 ' + randCount + ' 道题目，请核对分值后保存', false);
                }
                if (qBoxes.some(function (b) { return b.checked; })) {
                    var first = qBoxes.filter(function (b) { return b.checked; })[0];
                    first.scrollIntoView({ behavior: 'smooth', block: 'center' });
                }
            });
        }
        updateExamSummary();
    }
})();

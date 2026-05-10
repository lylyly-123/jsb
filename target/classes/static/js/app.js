document.addEventListener('DOMContentLoaded', function () {
    initTooltips();
    initDeleteConfirm();
    initRegisterValidation();
    initEvaluationCalculator();
    decorateBadges();
    initRiskChart();
    initPlanStatusChart();
    initWeeklyFollowupChart();
    initEvaluationLevelChart();
});

function initTooltips() {
    if (!window.bootstrap) return;
    document.querySelectorAll('[data-bs-toggle="tooltip"]').forEach(function (el) {
        new bootstrap.Tooltip(el);
    });
}

function initDeleteConfirm() {
    document.querySelectorAll('form').forEach(function (form) {
        var text = form.textContent || '';
        var action = form.getAttribute('action') || '';
        var isDelete = text.indexOf('删除') >= 0 || action.indexOf('delete') >= 0;
        if (!isDelete) return;
        form.addEventListener('submit', function (event) {
            if (!window.confirm('确认删除该数据？删除后可能无法恢复。')) {
                event.preventDefault();
            }
        });
        form.removeAttribute('onsubmit');
    });
}

function initRegisterValidation() {
    var form = document.getElementById('registerForm');
    if (!form) return;
    form.addEventListener('submit', function (event) {
        var password = document.getElementById('password');
        var confirmPassword = document.getElementById('confirmPassword');
        if (password && confirmPassword && password.value !== confirmPassword.value) {
            event.preventDefault();
            confirmPassword.setCustomValidity('两次输入的密码不一致');
            confirmPassword.reportValidity();
        } else if (confirmPassword) {
            confirmPassword.setCustomValidity('');
        }
    });
}

function initEvaluationCalculator() {
    var scores = document.querySelectorAll('.eval-score');
    var totalEl = document.getElementById('scoreTotal') || document.querySelector('[name="totalScore"]');
    var levelEl = document.getElementById('scoreLevel') || document.querySelector('[name="evaluationLevel"]');
    if (!scores.length || !totalEl || !levelEl) return;

    function calcLevel(total) {
        if (total <= 39) return '较差';
        if (total <= 69) return '一般';
        if (total <= 89) return '良好';
        return '优秀';
    }

    function setValue(el, value) {
        if ('value' in el) {
            el.value = value;
        } else {
            el.textContent = value;
        }
    }

    function updateScore() {
        var total = 0;
        scores.forEach(function (input) {
            var value = Number(input.value || 0);
            total += Number.isFinite(value) ? value : 0;
        });
        setValue(totalEl, String(total));
        setValue(levelEl, calcLevel(total));
    }

    scores.forEach(function (input) {
        input.addEventListener('input', updateScore);
    });
    updateScore();
}

function decorateBadges() {
    document.querySelectorAll('.badge').forEach(function (badge) {
        var text = badge.textContent.trim();
        if (text.indexOf('ADMIN') >= 0 || text.indexOf('系统管理员') >= 0) badge.classList.add('badge-admin');
        if (text.indexOf('MEDICAL') >= 0 || text.indexOf('医护') >= 0) badge.classList.add('badge-medical');
        if (text.indexOf('FAMILY') >= 0 || text.indexOf('家属') >= 0) badge.classList.add('badge-family');
        if (text.indexOf('高风险') >= 0 || text.indexOf('逾期') >= 0 || text.indexOf('较差') >= 0 || text.indexOf('需关注') >= 0) badge.classList.add('status-danger');
        if (text.indexOf('中风险') >= 0 || text.indexOf('待随访') >= 0 || text.indexOf('一般') >= 0) badge.classList.add('status-warning');
        if (text.indexOf('低风险') >= 0 || text.indexOf('已完成') >= 0 || text.indexOf('优秀') >= 0 || text.indexOf('启用') >= 0 || text.indexOf('稳定') >= 0) badge.classList.add('status-success');
        if (text.indexOf('良好') >= 0 || text.indexOf('随访中') >= 0 || text.indexOf('PENDING') >= 0) badge.classList.add('status-info');
        if (text.indexOf('禁用') >= 0 || text.indexOf('取消') >= 0 || text.indexOf('结案') >= 0) badge.classList.add('status-muted');
    });
}

function getChartData(canvasId, fallbackLabels, fallbackData) {
    var canvas = document.getElementById(canvasId);
    if (!canvas) return null;
    var labels = canvas.dataset.labels ? canvas.dataset.labels.split(',') : fallbackLabels;
    var data = canvas.dataset.values ? canvas.dataset.values.split(',').map(Number) : fallbackData;
    return { canvas: canvas, labels: labels, data: data };
}

function initRiskChart() {
    if (!window.Chart) return;
    var item = getChartData('riskChart', ['低风险', '中风险', '高风险'], [12, 7, 3]);
    if (!item) return;
    new Chart(item.canvas, {
        type: 'doughnut',
        data: {
            labels: item.labels,
            datasets: [{ data: item.data, backgroundColor: ['#27AE60', '#F2994A', '#EB5757'] }]
        },
        options: { responsive: true, maintainAspectRatio: false }
    });
}

function initPlanStatusChart() {
    if (!window.Chart) return;
    var item = getChartData('planStatusChart', ['待随访', '已完成', '已取消', '已逾期'], [8, 18, 2, 3]);
    if (!item) return;
    new Chart(item.canvas, {
        type: 'bar',
        data: {
            labels: item.labels,
            datasets: [{ label: '随访计划', data: item.data, backgroundColor: '#2F80ED' }]
        },
        options: { responsive: true, maintainAspectRatio: false, plugins: { legend: { display: false } } }
    });
}

function initWeeklyFollowupChart() {
    if (!window.Chart) return;
    var item = getChartData('weeklyFollowupChart', ['周一', '周二', '周三', '周四', '周五', '周六', '周日'], [2, 4, 3, 6, 5, 1, 2]);
    if (!item) return;
    new Chart(item.canvas, {
        type: 'line',
        data: {
            labels: item.labels,
            datasets: [{ label: '随访记录', data: item.data, borderColor: '#27AE60', backgroundColor: 'rgba(39,174,96,.12)', fill: true, tension: .35 }]
        },
        options: { responsive: true, maintainAspectRatio: false }
    });
}

function initEvaluationLevelChart() {
    if (!window.Chart) return;
    var item = getChartData('evaluationLevelChart', ['较差', '一般', '良好', '优秀'], [2, 8, 11, 5]);
    if (!item) return;
    new Chart(item.canvas, {
        type: 'bar',
        data: {
            labels: item.labels,
            datasets: [{ label: '评估等级', data: item.data, backgroundColor: ['#EB5757', '#F2994A', '#2F80ED', '#27AE60'] }]
        },
        options: { responsive: true, maintainAspectRatio: false, plugins: { legend: { display: false } } }
    });
}

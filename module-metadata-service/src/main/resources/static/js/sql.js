/**
 * sql.js - SQL 生成器模块
 */

/**
 * 加载 SQL Tab 的表下拉框
 */
async function loadSqlTables() {
    const dsId = document.getElementById('sqlDatasource').value;
    if (!dsId) return;
    const tables = await api(`${API_BASE}/metadata/tables?datasourceId=${dsId}`);
    document.getElementById('sqlTable').innerHTML = '<option value="">选择表</option>' +
        (Array.isArray(tables) ? tables.map(t => `<option value="${t.name}">${t.name}</option>`).join('') : '');
}

/**
 * 加载表的字段列表
 */
async function loadTableColumns() {
    const table = document.getElementById('sqlTable').value;
    const dsId = document.getElementById('sqlDatasource').value;
    if (!table || !dsId) return;

    const columns = await api(`${API_BASE}/metadata/tables/${encodeURIComponent(table)}/columns?datasourceId=${dsId}`);
    document.getElementById('columnList').innerHTML = (Array.isArray(columns) ? columns : []).map(c => `
        <label class="flex items-center gap-2 p-2 bg-slate-700/30 rounded cursor-pointer hover:bg-slate-700/50">
            <input type="checkbox" class="col-check w-4 h-4 rounded" value="${c.name || c.columnName}" checked>
            <span class="text-sm font-mono">${c.name || c.columnName}</span>
            <span class="text-xs text-slate-500 ml-auto">${c.dataType || c.type}</span>
        </label>
    `).join('') || '<div class="text-slate-500 text-sm">暂无字段信息</div>';
}

/**
 * 生成 SQL
 */
async function generateSQL(type) {
    const table = document.getElementById('sqlTable').value;
    if (!table) { showToast('请先选择表', 'error'); return; }

    document.querySelectorAll('.sql-btn').forEach(b => b.classList.remove('bg-cyan-600'));
    event.target.classList.add('bg-cyan-600');

    const condition = document.getElementById('sqlCondition').value;
    const columns = [...document.querySelectorAll('.col-check:checked')].map(c => c.value);

    // 根据类型调用不同的后端 API
    let apiUrl = '';
    if (type === 'create') {
        apiUrl = `${API_BASE}/sql/create-table`;
    } else if (type === 'insert') {
        apiUrl = `${API_BASE}/sql/insert`;
    } else if (type === 'select') {
        apiUrl = `${API_BASE}/sql/select`;
    } else if (type === 'update') {
        apiUrl = `${API_BASE}/sql/update`;
    } else if (type === 'delete') {
        apiUrl = `${API_BASE}/sql/delete`;
    }

    const result = await api(apiUrl, {
        method: 'POST',
        body: JSON.stringify({
            tableName: table,
            condition: condition,
            columns: columns
        })
    });

    document.getElementById('sqlResult').value = result || '-- 生成失败';
}

/**
 * 复制 SQL 到剪贴板
 */
function copySQL() {
    const sql = document.getElementById('sqlResult').value;
    navigator.clipboard.writeText(sql).then(() => showToast('已复制到剪贴板', 'success'));
}

/**
 * 格式化 SQL
 */
function formatSQL() {
    let sql = document.getElementById('sqlResult').value;
    sql = sql.replace(/,\s*/g, ',\n    ')
        .replace(/\bSELECT\b/gi, 'SELECT\n    ')
        .replace(/\bFROM\b/i, '\nFROM')
        .replace(/\bWHERE\b/i, '\nWHERE')
        .replace(/\bAND\b/g, '\n    AND')
        .replace(/\bOR\b/g, '\n    OR')
        .replace(/\bVALUES\b/i, '\nVALUES')
        .replace(/\bSET\b/i, '\nSET');
    document.getElementById('sqlResult').value = sql;
}

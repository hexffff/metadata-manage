/**
 * metadata.js - 元数据浏览模块
 */

/**
 * 加载元数据 Tab 的数据源下拉框
 */
async function loadMetadataDatasources() {
    const data = await api(`${API_BASE}/datasources`);
    if (!data) return;
    const dsSelect = document.getElementById('metadataDatasource');
    dsSelect.innerHTML = '<option value="">选择数据源</option>' +
        (Array.isArray(data) ? data.map(ds => `<option value="${ds.id}">${ds.name}</option>`).join('') : '');

    // 自动加载第一个数据源的 schema
    if (Array.isArray(data) && data.length > 0) {
        dsSelect.value = data[0].id;
        await loadMetadataSchemas(data[0].id);
    }
}

/**
 * 加载 Metadata Schemas
 */
async function loadMetadataSchemas(dsId) {
    if (!dsId) return;
    const schemas = await api(`${API_BASE}/metadata/schemas?datasourceId=${dsId}`);
    const schemaSelect = document.getElementById('metadataSchema');
    const schemaList = Array.isArray(schemas) ? schemas : [];
    schemaSelect.innerHTML = '<option value="">选择Schema</option>' +
        schemaList.map(s => `<option value="${s.name || s}">${s.name || s.fullName || s}</option>`).join('');

    if (schemaList.length > 0) {
        schemaSelect.value = schemaList[0].name || schemaList[0];
        loadMetadataTables();
    }
}

/**
 * 加载元数据表列表
 */
async function loadMetadataTables() {
    const dsId = document.getElementById('metadataDatasource').value;
    const schemaName = document.getElementById('metadataSchema').value;
    if (!dsId) {
        document.getElementById('metadataTable').innerHTML = '<tr><td colspan="5" class="px-4 py-8 text-center text-slate-500">请先选择数据源</td></tr>';
        return;
    }

    let url = `${API_BASE}/metadata/tables?datasourceId=${dsId}`;
    if (schemaName) url += `&schemaName=${encodeURIComponent(schemaName)}`;
    const tables = await api(url);
    if (!tables || !Array.isArray(tables)) {
        document.getElementById('metadataTable').innerHTML = '<tr><td colspan="5" class="px-4 py-8 text-center text-slate-500">暂无表数据</td></tr>';
        return;
    }

    // 统计字段数
    let fieldCount = 0;
    const rows = tables.map(t => {
        fieldCount += (t.columns?.length || 0);
        const tableName = t.name || t.tableName || '-';
        const schema = t.schema || schemaName || '-';
        return `
            <tr class="hover:bg-slate-700/30 cursor-pointer" onclick="showMetadataTableDetail('${encodeURIComponent(tableName)}', '${dsId}', '${encodeURIComponent(schema)}')">
                <td class="px-4 py-3 text-sm font-mono">${tableName}</td>
                <td class="px-4 py-3 text-sm">${t.tableType || 'TABLE'}</td>
                <td class="px-4 py-3 text-sm text-slate-400">${schema}</td>
                <td class="px-4 py-3 text-sm text-slate-400">${t.comment || t.remark || '-'}</td>
                <td class="px-4 py-3">
                    <button onclick="event.stopPropagation(); showMetadataTableDetail('${encodeURIComponent(tableName)}', '${dsId}', '${encodeURIComponent(schema)}')" class="text-xs px-2 py-1 bg-slate-700 hover:bg-slate-600 rounded transition">详情</button>
                </td>
            </tr>
        `;
    }).join('');

    document.getElementById('metadataTable').innerHTML = rows || '<tr><td colspan="5" class="px-4 py-8 text-center text-slate-500">暂无表数据</td></tr>';
    document.getElementById('stat-field').textContent = fieldCount;
}

/**
 * 兼容旧函数
 */
async function loadTables() { loadMetadataTables(); }

/**
 * 过滤表
 */
function filterTables() {
    const search = document.getElementById('tableSearch').value.toLowerCase();
    document.querySelectorAll('#metadataTable tr').forEach(row => {
        row.style.display = row.textContent.toLowerCase().includes(search) ? '' : 'none';
    });
}

/**
 * 显示表详情（字段列表）
 */
async function showMetadataTableDetail(tableName, dsId, schemaName) {
    tableName = decodeURIComponent(tableName || '');
    schemaName = decodeURIComponent(schemaName || '');

    let url = `${API_BASE}/metadata/tables/${encodeURIComponent(tableName)}/columns?datasourceId=${dsId}`;
    if (schemaName) url += `&schemaName=${encodeURIComponent(schemaName)}`;

    const columns = await api(url);
    const cols = Array.isArray(columns) ? columns : [];

    document.getElementById('modalTitle').textContent = `表结构: ${tableName}`;
    document.getElementById('modalContent').innerHTML = cols.length > 0 ? `
        <table class="w-full text-sm">
            <thead class="bg-slate-700/50"><tr><th class="px-2 py-2 text-left">字段名</th><th class="px-2 py-2 text-left">类型</th><th class="px-2 py-2 text-left">键</th><th class="px-2 py-2 text-left">说明</th></tr></thead>
            <tbody class="divide-y divide-slate-700/50">${cols.map(c => {
        const name = c.name || c.columnName || '-';
        const type = c.dataType || c.type || '-';
        const pk = c.primaryKey ? '🔑' : '';
        const fk = c.foreignKey ? '🔗' : '';
        const comment = c.comment || c.remark || '-';
        return `<tr><td class="px-2 py-2 font-mono">${name}</td><td class="px-2 py-2">${type}</td><td class="px-2 py-2">${pk}${fk}</td><td class="px-2 py-2 text-slate-400">${comment}</td></tr>`;
    }).join('')}</tbody>
        </table>
    ` : '<div class="text-center text-slate-500 py-8">暂无字段信息</div>';
    document.getElementById('modal').classList.remove('hidden');
    document.getElementById('modal').classList.add('flex');
}

/**
 * 显示表详情（兼容旧函数，用于 datasource tab）
 * @deprecated 建议使用 showMetadataTableDetail
 */
async function showTableDetail(tableName) {
    const dsId = currentDatasourceId || document.getElementById('datasourceSelect')?.value;
    const columns = await api(`${API_BASE}/metadata/columns?tableName=${tableName}&datasourceId=${dsId}`);
    const cols = Array.isArray(columns) ? columns : [];

    document.getElementById('modalTitle').textContent = `表结构: ${tableName}`;
    document.getElementById('modalContent').innerHTML = `
        <table class="w-full text-sm">
            <thead class="bg-slate-700/50"><tr><th class="px-2 py-2 text-left">字段名</th><th class="px-2 py-2 text-left">类型</th><th class="px-2 py-2 text-left">键</th><th class="px-2 py-2 text-left">说明</th></tr></thead>
            <tbody class="divide-y divide-slate-700/50">${cols.map(c => `
                <tr><td class="px-2 py-2 font-mono">${c.name || c.columnName || '-'}</td>
                <td class="px-2 py-2">${c.dataType || c.type || '-'}</td>
                <td class="px-2 py-2">${c.primaryKey ? '🔑' : (c.foreignKey ? '🔗' : '')}</td>
                <td class="px-2 py-2 text-slate-400">${c.comment || c.remark || '-'}</td>
                </tr>`).join('')}</tbody>
        </table>
    `;
    document.getElementById('modal').classList.remove('hidden');
    document.getElementById('modal').classList.add('flex');
}

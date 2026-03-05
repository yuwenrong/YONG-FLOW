const { createApp, ref, reactive, computed, onMounted } = Vue;
const { ElMessage, ElMessageBox } = ElementPlus;

const app = createApp({
    setup() {
        // 数据状态
        const workflows = ref([]);
        const currentWorkflow = ref(null);
        const searchKeyword = ref('');
        const filterStatus = ref('');
        const zoomLevel = ref(1);

        // 节点数据
        const nodes = ref([]);
        const draggingNode = ref(null);
        const dragOffset = reactive({ x: 0, y: 0 });

        // 对话框状态
        const createDialogVisible = ref(false);
        const nodePaletteVisible = ref(false);
        const isEditMode = ref(false);

        // 表单数据
        const workflowForm = reactive({
            id: null,
            name: '',
            description: '',
            version: '1.0',
            status: 'ACTIVE'
        });

        // 节点类型
        const nodeTypes = [
            {
                value: 'sequential',
                label: '顺序流程',
                description: '按顺序依次执行子任务'
            },
            {
                value: 'parallel',
                label: '并行流程',
                description: '同时并行执行多个子任务'
            },
            {
                value: 'task',
                label: '单个任务',
                description: '执行单个业务任务'
            },
            {
                value: 'condition',
                label: '条件判断',
                description: '根据条件选择执行路径'
            },
            {
                value: 'retry',
                label: '重试任务',
                description: '支持重试机制的任务'
            },
            {
                value: 'fallback',
                label: '降级任务',
                description: '支持降级策略的任务'
            }
        ];

        // 计算属性
        const filteredWorkflows = computed(() => {
            return workflows.value.filter(workflow => {
                const matchKeyword = !searchKeyword.value ||
                    workflow.name.toLowerCase().includes(searchKeyword.value.toLowerCase()) ||
                    (workflow.description && workflow.description.toLowerCase().includes(searchKeyword.value.toLowerCase()));

                const matchStatus = !filterStatus.value || workflow.status === filterStatus.value;

                return matchKeyword && matchStatus;
            });
        });

        // API调用
        const API_BASE = 'http://localhost:8080/api/workflows';

        const fetchWorkflows = async () => {
            try {
                const response = await fetch(API_BASE);
                const data = await response.json();
                workflows.value = data;
            } catch (error) {
                ElMessage.error('获取工作流列表失败');
                console.error('Error fetching workflows:', error);
            }
        };

        const createWorkflow = async () => {
            try {
                const workflowData = {
                    name: workflowForm.name,
                    description: workflowForm.description,
                    version: workflowForm.version,
                    status: workflowForm.status,
                    definition: JSON.stringify({
                        type: 'sequential',
                        id: 'workflow_' + Date.now(),
                        name: workflowForm.name,
                        description: workflowForm.description,
                        children: []
                    })
                };

                const response = await fetch(API_BASE, {
                    method: 'POST',
                    headers: { 'Content-Type': 'application/json' },
                    body: JSON.stringify(workflowData)
                });

                const data = await response.json();
                workflows.value.push(data);
                ElMessage.success('工作流创建成功');
                createDialogVisible.value = false;
                resetWorkflowForm();
                await fetchWorkflows();
                selectWorkflow(data);
            } catch (error) {
                ElMessage.error('创建工作流失败');
                console.error('Error creating workflow:', error);
            }
        };

        const updateWorkflow = async () => {
            if (!currentWorkflow.value) return;

            try {
                const workflowData = {
                    name: workflowForm.name,
                    description: workflowForm.description,
                    version: workflowForm.version,
                    status: workflowForm.status,
                    definition: currentWorkflow.value.definition
                };

                const response = await fetch(`${API_BASE}/${currentWorkflow.value.id}`, {
                    method: 'PUT',
                    headers: { 'Content-Type': 'application/json' },
                    body: JSON.stringify(workflowData)
                });

                const data = await response.json();
                Object.assign(currentWorkflow.value, data);
                ElMessage.success('工作流更新成功');
                createDialogVisible.value = false;
                await fetchWorkflows();
            } catch (error) {
                ElMessage.error('更新工作流失败');
                console.error('Error updating workflow:', error);
            }
        };

        const executeWorkflow = async () => {
            if (!currentWorkflow.value) return;

            try {
                ElMessage.info('正在执行工作流...');
                const response = await fetch(`${API_BASE}/${currentWorkflow.value.id}/execute`, {
                    method: 'POST',
                    headers: { 'Content-Type': 'application/json' },
                    body: JSON.stringify({ triggeredBy: 'user' })
                });

                const result = await response.json();

                if (result.success) {
                    ElMessage.success(`工作流执行成功！执行ID: ${result.executionId}`);
                } else {
                    ElMessage.error(`工作流执行失败: ${result.message}`);
                }
            } catch (error) {
                ElMessage.error('执行工作流失败');
                console.error('Error executing workflow:', error);
            }
        };

        // 方法
        const showCreateDialog = () => {
            isEditMode.value = false;
            resetWorkflowForm();
            createDialogVisible.value = true;
        };

        const showNodePalette = () => {
            if (!currentWorkflow.value) {
                ElMessage.warning('请先选择一个工作流');
                return;
            }
            nodePaletteVisible.value = true;
        };

        const saveWorkflowForm = () => {
            if (!workflowForm.name) {
                ElMessage.warning('请输入工作流名称');
                return;
            }

            if (isEditMode.value) {
                updateWorkflow();
            } else {
                createWorkflow();
            }
        };

        const resetWorkflowForm = () => {
            workflowForm.id = null;
            workflowForm.name = '';
            workflowForm.description = '';
            workflowForm.version = '1.0';
            workflowForm.status = 'ACTIVE';
        };

        const selectWorkflow = (workflow) => {
            currentWorkflow.value = workflow;
            try {
                const definition = JSON.parse(workflow.definition);
                nodes.value = definition.children || [];
            } catch (error) {
                nodes.value = [];
            }
        };

        const filterWorkflows = () => {
            // 自动触发计算属性更新
        };

        const addNode = (type) => {
            const nodeType = nodeTypes.find(t => t.value === type);
            const newNode = {
                id: 'node_' + Date.now(),
                name: nodeType.label,
                description: nodeType.description,
                type: type,
                x: 50 + Math.random() * 300,
                y: 50 + Math.random() * 400,
                children: []
            };
            nodes.value.push(newNode);
            nodePaletteVisible.value = false;
            ElMessage.success('节点添加成功');
        };

        const deleteNode = (nodeId) => {
            ElMessageBox.confirm('确定要删除这个节点吗？', '提示', {
                confirmButtonText: '确定',
                cancelButtonText: '取消',
                type: 'warning'
            }).then(() => {
                nodes.value = nodes.value.filter(node => node.id !== nodeId);
                ElMessage.success('节点删除成功');
            }).catch(() => {});
        };

        const startDrag = (node, event) => {
            draggingNode.value = node;
            dragOffset.x = event.clientX - node.x;
            dragOffset.y = event.clientY - node.y;

            document.addEventListener('mousemove', onDrag);
            document.addEventListener('mouseup', stopDrag);
        };

        const onDrag = (event) => {
            if (draggingNode.value) {
                draggingNode.value.x = event.clientX - dragOffset.x;
                draggingNode.value.y = event.clientY - dragOffset.y;
            }
        };

        const stopDrag = () => {
            draggingNode.value = null;
            document.removeEventListener('mousemove', onDrag);
            document.removeEventListener('mouseup', stopDrag);
        };

        const saveWorkflow = async () => {
            if (!currentWorkflow.value) return;

            try {
                const definition = {
                    type: 'sequential',
                    id: 'workflow_' + currentWorkflow.value.id,
                    name: currentWorkflow.value.name,
                    description: currentWorkflow.value.description,
                    children: nodes.value
                };

                const workflowData = {
                    name: currentWorkflow.value.name,
                    description: currentWorkflow.value.description,
                    definition: JSON.stringify(definition),
                    status: currentWorkflow.value.status
                };

                const response = await fetch(`${API_BASE}/${currentWorkflow.value.id}`, {
                    method: 'PUT',
                    headers: { 'Content-Type': 'application/json' },
                    body: JSON.stringify(workflowData)
                });

                if (response.ok) {
                    ElMessage.success('工作流保存成功');
                    currentWorkflow.value.definition = JSON.stringify(definition);
                    await fetchWorkflows();
                } else {
                    throw new Error('保存失败');
                }
            } catch (error) {
                ElMessage.error('保存工作流失败');
                console.error('Error saving workflow:', error);
            }
        };

        const zoomIn = () => {
            if (zoomLevel.value < 2) {
                zoomLevel.value += 0.1;
            }
        };

        const zoomOut = () => {
            if (zoomLevel.value > 0.5) {
                zoomLevel.value -= 0.1;
            }
        };

        const fitToScreen = () => {
            zoomLevel.value = 1;
        };

        // 生命周期
        onMounted(() => {
            fetchWorkflows();
        });

        return {
            workflows,
            currentWorkflow,
            searchKeyword,
            filterStatus,
            zoomLevel,
            nodes,
            createDialogVisible,
            nodePaletteVisible,
            isEditMode,
            workflowForm,
            nodeTypes,
            filteredWorkflows,
            fetchWorkflows,
            showCreateDialog,
            showNodePalette,
            saveWorkflowForm,
            selectWorkflow,
            filterWorkflows,
            addNode,
            deleteNode,
            startDrag,
            saveWorkflow,
            executeWorkflow,
            zoomIn,
            zoomOut,
            fitToScreen
        };
    }
});

// 注册所有图标
for (const [key, component] of Object.entries(ElementPlusIconsVue)) {
    app.component(key, component);
}

app.use(ElementPlus);
app.mount('#app');

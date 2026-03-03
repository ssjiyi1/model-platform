/**
 * HTTP请求封装工具类
 */
const ApiClient = {
    baseUrl: '/api',

    /**
     * 发送GET请求
     */
    async get(url, params = {}) {
        const queryString = new URLSearchParams(params).toString();
        const fullUrl = queryString ? `${this.baseUrl}${url}?${queryString}` : `${this.baseUrl}${url}`;

        const response = await fetch(fullUrl, {
            method: 'GET',
            headers: {
                'Content-Type': 'application/json'
            }
        });

        return this.handleResponse(response);
    },

    /**
     * 发送POST请求
     */
    async post(url, data = {}) {
        const response = await fetch(`${this.baseUrl}${url}`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json'
            },
            body: JSON.stringify(data)
        });

        return this.handleResponse(response);
    },

    /**
     * 发送PUT请求
     */
    async put(url, data = {}) {
        const response = await fetch(`${this.baseUrl}${url}`, {
            method: 'PUT',
            headers: {
                'Content-Type': 'application/json'
            },
            body: JSON.stringify(data)
        });

        return this.handleResponse(response);
    },

    /**
     * 发送DELETE请求
     */
    async delete(url) {
        const response = await fetch(`${this.baseUrl}${url}`, {
            method: 'DELETE',
            headers: {
                'Content-Type': 'application/json'
            }
        });

        return this.handleResponse(response);
    },

    /**
     * 处理响应
     */
    async handleResponse(response) {
        const result = await response.json();

        if (result.code === 200) {
            return result.data;
        } else {
            throw new Error(result.message || '请求失败');
        }
    }
};

/**
 * 渠道管理API
 */
const ChannelApi = {
    /**
     * 获取渠道列表
     */
    getList(params = {}) {
        return ApiClient.get('/channels', params);
    },

    /**
     * 获取渠道详情
     */
    getDetail(id) {
        return ApiClient.get(`/channels/${id}`);
    },

    /**
     * 创建渠道
     */
    create(data) {
        return ApiClient.post('/channels', data);
    },

    /**
     * 更新渠道
     */
    update(id, data) {
        return ApiClient.put(`/channels/${id}`, data);
    },

    /**
     * 删除渠道
     */
    delete(id) {
        return ApiClient.delete(`/channels/${id}`);
    },

    /**
     * 切换状态
     */
    toggleStatus(id) {
        return ApiClient.put(`/channels/${id}/toggle-status`);
    },

    /**
     * 测试连通性
     */
    testConnection(id) {
        return ApiClient.post(`/channels/${id}/test`);
    },

    /**
     * 获取可用渠道选项
     */
    getOptions(modelType) {
        return ApiClient.get('/channels/options', { modelType });
    }
};

/**
 * 聊天API
 */
const ChatApi = {
    /**
     * 发送消息
     */
    sendMessage(data) {
        return ApiClient.post('/chat/message', data);
    },

    /**
     * 获取可用模型列表
     */
    getModels() {
        return ApiClient.get('/chat/models');
    }
};

/**
 * 工具函数
 */
const Utils = {
    /**
     * 显示提示消息
     */
    showMessage(message, type = 'info') {
        const colors = {
            success: '#52c41a',
            error: '#ff4d4f',
            warning: '#faad14',
            info: '#1890ff'
        };

        const toast = document.createElement('div');
        toast.style.cssText = `
            position: fixed;
            top: 80px;
            right: 24px;
            padding: 12px 24px;
            background: ${colors[type]};
            color: white;
            border-radius: 4px;
            z-index: 9999;
            animation: fadeIn 0.3s;
        `;
        toast.textContent = message;
        document.body.appendChild(toast);

        setTimeout(() => {
            toast.style.animation = 'fadeOut 0.3s';
            setTimeout(() => toast.remove(), 300);
        }, 3000);
    },

    /**
     * 格式化日期时间
     */
    formatDateTime(dateStr) {
        if (!dateStr) return '-';
        const date = new Date(dateStr);
        return date.toLocaleString('zh-CN', {
            year: 'numeric',
            month: '2-digit',
            day: '2-digit',
            hour: '2-digit',
            minute: '2-digit',
            second: '2-digit'
        });
    },

    /**
     * 确认对话框
     */
    confirm(message) {
        return window.confirm(message);
    }
};

// 添加CSS动画
const style = document.createElement('style');
style.textContent = `
    @keyframes fadeIn {
        from { opacity: 0; transform: translateY(-10px); }
        to { opacity: 1; transform: translateY(0); }
    }
    @keyframes fadeOut {
        from { opacity: 1; transform: translateY(0); }
        to { opacity: 0; transform: translateY(-10px); }
    }
`;
document.head.appendChild(style);
// ========================================
// Harness 工程管理系统 - 自动化测试脚本
// ========================================
// 功能: 端到端自动化测试，覆盖所有核心功能
// 作者: quanleilei
// 日期: 2026-04-20
// ========================================

const puppeteer = require('puppeteer');
const chalk = require('chalk');

// 测试配置
const BASE_URL = 'http://localhost';
const API_URL = 'http://localhost:8080/api';

// 颜色日志
const log = {
    info: (msg) => console.log(chalk.blue('[INFO]'), msg),
    success: (msg) => console.log(chalk.green('[SUCCESS]'), msg),
    error: (msg) => console.log(chalk.red('[ERROR]'), msg),
    warn: (msg) => console.log(chalk.yellow('[WARN]'), msg),
    step: (msg) => console.log(chalk.cyan('[STEP]'), msg)
};

// 测试结果统计
const testResults = {
    total: 0,
    passed: 0,
    failed: 0,
    tests: []
};

// 测试超时时间
const TEST_TIMEOUT = 30000;

// 延迟函数
const delay = (ms) => new Promise(resolve => setTimeout(resolve, ms));

// 测试类
class HarnessE2ETest {
    constructor() {
        this.browser = null;
        this.page = null;
        this.authToken = null;
    }

    // 初始化浏览器
    async init() {
        log.step('初始化测试环境...');
        this.browser = await puppeteer.launch({
            headless: true,
            args: ['--no-sandbox', '--disable-setuid-sandbox']
        });
        this.page = await this.browser.newPage();
        await this.page.setViewport({ width: 1920, height: 1080 });

        // 设置默认超时
        this.page.setDefaultTimeout(TEST_TIMEOUT);
        log.success('浏览器初始化完成');
    }

    // 关闭浏览器
    async close() {
        if (this.browser) {
            await this.browser.close();
            log.info('浏览器已关闭');
        }
    }

    // 运行测试
    async runTest(testName, testFunc) {
        testResults.total++;
        log.step(`运行测试: ${testName}`);

        try {
            await testFunc();
            testResults.passed++;
            testResults.tests.push({ name: testName, status: 'PASSED' });
            log.success(`✓ ${testName} 通过`);
        } catch (error) {
            testResults.failed++;
            testResults.tests.push({ name: testName, status: 'FAILED', error: error.message });
            log.error(`✗ ${testName} 失败: ${error.message}`);
        }
    }

    // 用户登录测试
    async testUserLogin() {
        await this.runTest('用户登录', async () => {
            await this.page.goto(`${BASE_URL}/login`);

            // 等待页面加载
            await this.page.waitForSelector('.login-container');

            // 填写登录表单
            await this.page.type('input[placeholder="用户名"]', 'admin');
            await this.page.type('input[placeholder="密码"]', 'admin123');

            // 点击登录按钮
            await this.page.click('button[type="primary"]');

            // 等待跳转到控制台
            await this.page.waitForNavigation();
            await this.page.waitForSelector('.dashboard');

            // 验证登录成功
            const currentUrl = this.page.url();
            if (!currentUrl.includes('/dashboard')) {
                throw new Error('登录后未跳转到控制台页面');
            }

            // 保存认证信息
            this.authToken = await this.page.evaluate(() => localStorage.getItem('token'));
        });
    }

    // 控制台加载测试
    async testDashboardLoad() {
        await this.runTest('控制台加载', async () => {
            await this.page.goto(`${BASE_URL}/dashboard`);

            // 等待页面加载
            await this.page.waitForSelector('.dashboard');

            // 验证统计卡片显示
            const stats = await this.page.$$('.stat-card');
            if (stats.length !== 4) {
                throw new Error(`统计卡片数量不正确，期望4个，实际${stats.length}个`);
            }

            // 验证系统信息显示
            const systemInfo = await this.page.$('.el-descriptions');
            if (!systemInfo) {
                throw new Error('系统信息未显示');
            }
        });
    }

    // 用户管理功能测试
    async testUserManagement() {
        await this.runTest('用户管理', async () => {
            await this.page.goto(`${BASE_URL}/users`);

            // 等待页面加载
            await this.page.waitForSelector('.user-management');

            // 验证表格显示
            const table = await this.page.$('el-table');
            if (!table) {
                throw new Error('用户表格未显示');
            }

            // 验证搜索功能
            await this.page.type('input[placeholder="请输入用户名"]', 'admin');
            await this.page.click('button:has-text("搜索")');
            await delay(1000);

            // 验证新增按钮
            const addButton = await this.page.$('button:has-text("新增用户")');
            if (!addButton) {
                throw new Error('新增用户按钮未找到');
            }
        });
    }

    // 流程策略管理测试
    async testWorkflowPolicyManagement() {
        await this.runTest('流程策略管理', async () => {
            await this.page.goto(`${BASE_URL}/policies`);

            await this.page.waitForSelector('.policy-management');

            // 验证策略列表
            const table = await this.page.$('el-table');
            if (!table) {
                throw new Error('策略表格未显示');
            }

            // 验证操作按钮
            const publishButton = await this.page.$('button:has-text("发布")');
            if (publishButton) {
                log.info('找到发布按钮，功能正常');
            }
        });
    }

    // 风险管理测试
    async testRiskManagement() {
        await this.runTest('风险管理', async () => {
            await this.page.goto(`${BASE_URL}/risks`);

            await this.page.waitForSelector('.risk-management');

            // 验证风险列表
            const table = await this.page.$('el-table');
            if (!table) {
                throw new Error('风险表格未显示');
            }

            // 验证紧急风险按钮
            const urgentButton = await this.page.$('button:has-text("紧急风险")');
            if (!urgentButton) {
                throw new Error('紧急风险按钮未找到');
            }
        });
    }

    // 审计日志测试
    async testAuditLogs() {
        await this.runTest('审计日志', async () => {
            await this.page.goto(`${BASE_URL}/audit-logs`);

            await this.page.waitForSelector('.audit-log-view');

            // 验证日志列表
            const table = await this.page.$('el-table');
            if (!table) {
                throw new Error('日志表格未显示');
            }

            // 验证筛选功能
            const failedButton = await this.page.$('button:has-text("失败日志")');
            if (!failedButton) {
                throw new Error('失败日志按钮未找到');
            }
        });
    }

    // 行为约束测试
    async testBehaviorConstraints() {
        await this.runTest('行为约束', async () => {
            await this.page.goto(`${BASE_URL}/constraints`);

            await this.page.waitForSelector('.constraint-management');

            // 验证约束列表
            const table = await this.page.$('el-table');
            if (!table) {
                throw new Error('约束表格未显示');
            }

            // 验证状态标签
            const statusTags = await this.page.$$('el-tag');
            if (statusTags.length === 0) {
                throw new Error('状态标签未显示');
            }
        });
    }

    // API测试
    async testAPIEndpoints() {
        // 用户API测试
        await this.runTest('用户API', async () => {
            const response = await fetch(`${API_URL}/users?page=1&size=10`);
            const data = await response.json();

            if (!data.success) {
                throw new Error('用户API请求失败');
            }

            if (!data.data || !Array.isArray(data.data)) {
                throw new Error('用户API返回数据格式错误');
            }
        });

        // 策略API测试
        await this.runTest('策略API', async () => {
            const response = await fetch(`${API_URL}/policies`);
            const data = await response.json();

            if (!data.success) {
                throw new Error('策略API请求失败');
            }
        });

        // 风险API测试
        await this.runTest('风险API', async () => {
            const response = await fetch(`${API_URL}/risks`);
            const data = await response.json();

            if (!data.success) {
                throw new Error('风险API请求失败');
            }
        });
    }

    // 生成测试报告
    generateReport() {
        console.log('\n' + '='.repeat(60));
        console.log('📊 测试报告');
        console.log('='.repeat(60));
        console.log(`总测试数: ${testResults.total}`);
        console.log(`通过: ${chalk.green(testResults.passed)}`);
        console.log(`失败: ${chalk.red(testResults.failed)}`);
        console.log(`成功率: ${((testResults.passed / testResults.total) * 100).toFixed(2)}%`);
        console.log('\n详细结果:');

        testResults.tests.forEach(test => {
            const status = test.status === 'PASSED' ? '✓' : '✗';
            const color = test.status === 'PASSED' ? chalk.green : chalk.red;
            console.log(color(`${status} ${test.name}`));
            if (test.error) {
                console.log(chalk.red(`  错误: ${test.error}`));
            }
        });

        console.log('\n' + '='.repeat(60));

        // 返回测试是否全部通过
        return testResults.failed === 0;
    }

    // 运行所有测试
    async runAllTests() {
        try {
            await this.init();

            // UI测试
            await this.testUserLogin();
            await this.testDashboardLoad();
            await this.testUserManagement();
            await this.testWorkflowPolicyManagement();
            await this.testRiskManagement();
            await this.testAuditLogs();
            await this.testBehaviorConstraints();

            // API测试
            await this.testAPIEndpoints();

            // 生成报告
            const allPassed = this.generateReport();

            if (allPassed) {
                log.success('🎉 所有测试通过！');
            } else {
                log.error('⚠️  部分测试失败，请检查系统功能');
            }

            return allPassed;

        } catch (error) {
            log.error(`测试执行失败: ${error.message}`);
            return false;
        } finally {
            await this.close();
        }
    }
}

// 主函数
async function main() {
    console.log('\n' + '='.repeat(60));
    console.log('🧪 Harness 工程管理系统 - 自动化测试');
    console.log('='.repeat(60));
    console.log('作者: quanleilei');
    console.log('日期: 2026-04-20');
    console.log('='.repeat(60) + '\n');

    const tester = new HarnessE2ETest();
    const success = await tester.runAllTests();

    process.exit(success ? 0 : 1);
}

// 运行测试
if (require.main === module) {
    main().catch(error => {
        log.error(`测试执行异常: ${error.message}`);
        process.exit(1);
    });
}

module.exports = HarnessE2ETest;
#!/bin/bash

echo "========================================"
echo "工作流编排工具 - 快速接入Demo"
echo "========================================"
echo ""

echo "正在启动快速接入Demo..."
echo ""
echo "Demo将演示以下场景："
echo "  1. 简单的顺序执行"
echo "  2. 带重试机制的执行"
echo "  3. 带降级机制的执行"
echo "  4. 完整的订单处理流程"
echo ""
echo "请查看控制台输出了解执行详情..."
echo ""

cd quickstart-demo
mvn spring-boot:run

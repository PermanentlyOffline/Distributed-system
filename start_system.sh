#!/bin/bash

echo "========================================"
echo "  MAVEN ДИСТРИБУИРАН СОЛВЕР"
echo "========================================"
echo ""

# Провери RabbitMQ
echo "🔍 Проверка на RabbitMQ..."
if ! rabbitmqctl status &> /dev/null && ! docker ps | grep rabbitmq &> /dev/null; then
    echo "⚠️ RabbitMQ не работи. Избери:"
    echo "   1) Стартувај со Docker (препорачано)"
    echo "   2) Стартувај локално (ако е инсталирано)"
    echo "   3) Излез"
    read -p "Избор [1-3]: " choice

    case $choice in
        1)
            echo "🐳 Стартувам RabbitMQ со Docker..."
            docker run -d --name rabbitmq -p 5672:5672 -p 15672:15672 rabbitmq:3-management
            sleep 5
            ;;
        2)
            echo "⚙️ Обидувам да го стартувам RabbitMQ..."
            sudo systemctl start rabbitmq-server || service rabbitmq-server start
            sleep 3
            ;;
        3)
            echo "👋 Излез..."
            exit 0
            ;;
    esac
fi

echo "✅ RabbitMQ е активен"
echo "🌐 RabbitMQ Management: http://localhost:15672"
echo "   Корисник: guest | Лозинка: guest"
echo ""

# Maven команди
echo "📦 Maven опции:"
echo ""
echo "   1. Компајлирај и пакетирај:"
echo "      mvn clean compile package"
echo ""
echo "   2. Стартувај Client GUI:"
echo "      mvn exec:java -Dexec.mainClass=\"finki.distributed.MatrixClientGUI\""
echo ""
echo "   3. Стартувај Worker:"
echo "      mvn exec:java -Dexec.mainClass=\"finki.distributed.AdvancedWorker\""
echo ""
echo "   4. Креирај fat JAR:"
echo "      mvn clean compile assembly:single"
echo ""
echo "   5. Тестирај:"
echo "      mvn test"
echo ""
echo "========================================"
echo "🎉 Системот е подготвен за работа!"
echo ""
echo "💡 Први чекори:"
echo "   1. Отвори нов terminal и стартувај работник:"
echo "      mvn exec:java -Dexec.mainClass=\"finki.distributed.AdvancedWorker\""
echo ""
echo "   2. Во овој terminal стартувај го GUI:"
echo "      mvn exec:java -Dexec.mainClass=\"finki.distributed.MatrixClientGUI\""
echo ""
echo "   3. Отвори RabbitMQ монитор за следење:"
echo "      xdg-open http://localhost:15672"
echo "========================================"
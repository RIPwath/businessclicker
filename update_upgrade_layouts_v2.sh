#!/bin/bash

# Массив имен файлов, которые нужно обновить
FILES=(
  "app/src/main/res/layout/layout_click_power_upgrade.xml"
  "app/src/main/res/layout/layout_software_upgrade.xml"
  "app/src/main/res/layout/layout_finance_upgrade.xml"
  "app/src/main/res/layout/layout_hardware_upgrade.xml"
  "app/src/main/res/layout/layout_marketing_upgrade.xml"
  "app/src/main/res/layout/layout_network_upgrade.xml"
  "app/src/main/res/layout/layout_advertising_upgrade.xml"
  "app/src/main/res/layout/layout_research_upgrade.xml"
  "app/src/main/res/layout/layout_expansion_upgrade.xml"
)

# Имена улучшений (соответствующие строковым ресурсам)
UPGRADE_NAMES=(
  "click_power"
  "software"
  "finance"
  "hardware"
  "marketing"
  "network"
  "advertising"
  "research"
  "expansion"
)

# Обновление каждого файла
for i in "${!FILES[@]}"; do
  FILE="${FILES[$i]}"
  UPGRADE="${UPGRADE_NAMES[$i]}"
  
  # Имя с первой буквой в верхнем регистре (camelCase)
  UPGRADE_UC="$(tr '[:lower:]' '[:upper:]' <<< ${UPGRADE:0:1})${UPGRADE:1}"
  
  echo "Обновление файла $FILE для улучшения $UPGRADE_UC..."
  
  # Изменяем тег TextView с описанием (где ранее был @string/xxx_desc)
  # Меняем его на dynamicValueText c id="${UPGRADE}ValueText"
  sed -i -E "s/<TextView([^>]*)text=\"@string\/${UPGRADE}_desc\"([^>]*)>/<TextView\1id=\"@+id\/${UPGRADE}ValueText\"\2text=\"0\\$\/sec\"\2textColor=\"@color\/gold\"\2textStyle=\"bold\">/g" "$FILE"
  
  # Удаляем оригинальный ValueText в нижней части
  # Это более сложная операция, которая требует многострочного поиска и замены
  # Сначала находим строку с id="${UPGRADE}ValueText", затем удаляем весь блок TextView
  sed -i -E "/<TextView[^>]*id=\"@\\+id\/${UPGRADE}ValueText\"/{
    s/<TextView[^>]*id=\"@\\+id\/${UPGRADE}ValueText\"[^>]*>[^<]*<\/TextView>/<TextView\n                    android:layout_width=\"wrap_content\"\n                    android:layout_height=\"wrap_content\"\n                    android:text=\"Детали\"\n                    android:textSize=\"12sp\"\n                    android:textColor=\"@color\/light_gray\"\/>/g
  }" "$FILE"
  
  echo "Файл $FILE обновлен!"
done

echo "Все файлы обновлены!" 
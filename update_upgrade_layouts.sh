#!/bin/bash

# Массив имен файлов, которые нужно обновить
FILES=(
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
  
  # Названия файлов в верхнем регистре для первой буквы
  UPGRADE_UC="$(tr '[:lower:]' '[:upper:]' <<< ${UPGRADE:0:1})${UPGRADE:1}"
  
  echo "Обновление файла $FILE для улучшения $UPGRADE_UC..."
  
  # Замена текста названия на строковый ресурс
  sed -i "s/android:text=\"$UPGRADE_UC\"/android:text=\"@string\/$UPGRADE\"/g" "$FILE"
  
  # Замена текста Level:
  sed -i 's/android:text="Level: "/android:text="@string\/level"/g' "$FILE"
  
  # Добавление текста ": " после уровня
  sed -i '/<TextView.*android:text="@string\/level"/a \                    <TextView\n                        android:layout_width="wrap_content"\n                        android:layout_height="wrap_content"\n                        android:text=": "\n                        android:textSize="12sp"\n                        android:textColor="@color/white"/>' "$FILE"
  
  # Замена текста Income/Current:
  sed -i 's/android:text="Income: "/android:text="@string\/current"/g' "$FILE"
  sed -i 's/android:text="Current: "/android:text="@string\/current"/g' "$FILE"
  
  # Добавление текста ": " после Current
  sed -i '/<TextView.*android:text="@string\/current"/a \                    <TextView\n                        android:layout_width="wrap_content"\n                        android:layout_height="wrap_content"\n                        android:text=": "\n                        android:textSize="12sp"\n                        android:textColor="@color/white"/>' "$FILE"
  
  # Замена текста уровня для заблокированного улучшения
  sed -i 's/android:text="Уровень [0-9]*"/android:text="@string\/level_required"/g' "$FILE"
  
  echo "Файл $FILE обновлен!"
done

echo "Все файлы обновлены!" 
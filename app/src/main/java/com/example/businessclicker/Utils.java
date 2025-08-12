package com.example.businessclicker;

import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.util.Locale;

public class Utils {

    /**
     * Форматирует число в удобочитаемый вид (K, M, B)
     * @param number число для форматирования
     * @return строка с отформатированным числом
     */
    public static String formatNumber(int number) {
        if (number < 1000) return String.valueOf(number);
        
        int exp = (int) (Math.log(number) / Math.log(1000));
        
        // Создаем форматтер с учетом текущей локали
        DecimalFormat format = (DecimalFormat) NumberFormat.getNumberInstance(Locale.getDefault());
        format.applyPattern("0.#");
        
        String value = format.format(number / Math.pow(1000, exp));
        
        return value + "" + "KMB".charAt(exp-1);
    }
    
    /**
     * Форматирует длинное число в удобочитаемый вид (K, M, B, T)
     * @param number длинное число для форматирования
     * @return строка с отформатированным числом
     */
    public static String formatNumber(long number) {
        if (number < 1000) return String.valueOf(number);
        
        int exp = (int) (Math.log(number) / Math.log(1000));
        
        // Создаем форматтер с учетом текущей локали
        DecimalFormat format = (DecimalFormat) NumberFormat.getNumberInstance(Locale.getDefault());
        format.applyPattern("0.#");
        
        String value = format.format(number / Math.pow(1000, exp));
        
        // Используем расширенную шкалу для очень больших чисел
        String suffix = "KMBTQ"; // K, M, B, T (триллион), Q (квадриллион)
        if (exp <= suffix.length()) {
            return value + suffix.charAt(exp-1);
        } else {
            return value + "e" + (exp * 3);  // Научная нотация для очень больших чисел
        }
    }
} 
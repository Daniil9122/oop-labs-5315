/** Сортировка массива по убыванию. */
public class Lab1 {
 
    static int[] numbers = {21, -7, 5, 13, 0, 34, -2, 9};
 
    public static void main(String[] args) {
 
        System.out.println("Исходный массив:");
 
        for (int i = 0; i < numbers.length; i++) {
            System.out.println("numbers[" + i + "] = " + numbers[i]);
        }
 
        // Сортировка массива по убыванию
        for (int i = 0; i < numbers.length - 1; i++) {
            for (int j = i + 1; j < numbers.length; j++) {
 
                if (numbers[i] < numbers[j]) {
                    int temp = numbers[i];
                    numbers[i] = numbers[j];
                    numbers[j] = temp;
                }
            }
        }
 
        System.out.println("\nМассив после сортировки по убыванию:");

        for (int i = 0; i < numbers.length; i++) {
            System.out.println("numbers[" + i + "] = " + numbers[i]);
        }
    }
}

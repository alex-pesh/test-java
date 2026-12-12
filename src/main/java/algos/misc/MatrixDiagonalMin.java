package algos.misc;

public class MatrixDiagonalMin {

	public static void main(String[] args) throws Exception {
		task();
	}


	/*
		Дан массив NxN. Напишите программу на Java которая находит минимальный элемент диагонали в таблице,
		без учёта элемента пересечения диагоналей.
	 */
	public static void task() {
		int[][] array =  {
				{1,  8,  2,   2, 13, 6},
				{6,  7,  33,  1, 12, 45},
				{3,  2, -24,  5, -2, 3},
				{75, 68, 9,   5,  0, 8},
				{5,  8,  49,  0,  3, 4},
				{20, 88, 55, -5, 56, 2}
		};


		int n = array.length;
		int min = Integer.MAX_VALUE;

/*
		// O(N²)
		for (int i = 0; i < array.length; i++) {
			for (int j = array.length-1; j > 0; j--) {
				if (i != j && i + j == array.length - 1) {
					min = Math.min(min, array[i][j]);
				}
			}
		}
*/

		// Побочная диагональ — это всегда ровно N элементов, где j = N - 1 - i. Достаточно одного цикла O(N).

		for (int i = 0; i < n; i++) {
			int j = n - 1 - i;
			if (i == j) {
				continue; 	// Здесь i == j на побочной диагонали возможно только когда n нечётное
			}				// (поскольку i + j = n - 1, и если i == j, то 2*i = n - 1, откуда n = 2*i + 1).
			//				// Для чётного N условие i == j никогда не выполнится на побочной диагонали, и все N элементов будут рассмотрены — что и верно.
			min = Math.min(min, array[i][j]);
		}

		System.out.println(STR."Min: \{min}");
	}
}

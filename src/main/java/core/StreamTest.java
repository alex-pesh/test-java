package core;

import lombok.SneakyThrows;

import java.util.*;
import java.util.concurrent.ForkJoinPool;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;

public class StreamTest {

	public static void main(String[] args) throws Exception {
		spliteratorTrySplitTest();
//		spliteratorTryAdvanceTest();
//		parallelPooledTest();
	}



//	выделить уникальные строки на основе их длины
	public static void stringsDistinctLength() {
		var result = Stream.of("foo", "bar", "baz", "quux")
				.map(DistinctByLength::new)
				.distinct()
				.map(DistinctByLength::str)
				.toList();

		System.out.println(result);
	}

	record DistinctByLength(String str) {

		@Override public boolean equals(Object obj) {
			return obj instanceof DistinctByLength(String str1) && str.length() == str1.length();
		}
		@Override public int hashCode() {
			return str.length();
		}
	}


	/**
	 * Используется дефолтный ForkJoinPool.commonPool() с параллелизмом по количеству ядер
	 */
	public static void parallelTest() {

		List<Integer> list = IntStream.range(1, 17).boxed().toList();
		list.parallelStream()
				.forEach(i -> {
					System.out.println("Start thread  " + Thread.currentThread().threadId() + ": " + i);
					try {
						Thread.sleep(1000);
					} catch (InterruptedException e) {
						throw new RuntimeException(e);
					}
					System.out.println("Finish thread " + Thread.currentThread().threadId() + ": " + i);
				});
	}



	@SneakyThrows
	public static void parallelPooledTest() {

		List<Integer> list = IntStream.range(1, 17).boxed().toList();
		ForkJoinPool pool = new ForkJoinPool(5);

		pool.submit(() ->
				list.parallelStream()
						.forEach(i -> {
							System.out.printf("Start %d : %d%n", Thread.currentThread().threadId(), i);
							try {
								long delay = (long) (1000 + Math.random() * 1000);
								Thread.sleep(delay);
							} catch (InterruptedException e) {
								throw new RuntimeException(e);
							}
							System.out.printf("Finish %d : %d%n", Thread.currentThread().threadId(), i);
						})
		).get();
	}


	public static void spliteratorTryAdvanceTest() {
		List<String[]> values = Stream.generate(() -> new String[]{"Value"})
				.limit(10)
				.toList();

		Spliterator<String[]> spliterator = values.stream().spliterator();
		while (spliterator.tryAdvance(value -> value[0] += "__updated"));

		values.forEach(value -> System.out.println(value[0]));
	}


	public static void spliteratorTrySplitTest() {
		List<String[]> values = Stream.generate(() -> new String[]{"Value"})
				.limit(20)
				.toList();

		Spliterator<String[]> spliterator = values.stream().spliterator();
		Spliterator<String[]> spliterator2 = spliterator.trySplit();

		StreamSupport.stream(spliterator2, false)
				.findFirst().ifPresent(value ->
						System.out.printf("Value taken from spliterator2: %s%n", value[0])
				);

		System.out.printf("Size of spliterator: %d%n", spliterator.estimateSize());
		System.out.printf("Size of spliterator2: %d%n%n", spliterator2.estimateSize());

		spliterator.forEachRemaining((value -> value[0] += "_updated"));

		values.forEach(value -> System.out.println(value[0]));
	}




	/*
	Данная таблица представлена в формате
	List<Map<String,String>>, где каждый элемент list - строка, key в map - название столбца, value в map - значение ячейки

	Задача:
	- вывести средний возраст всех сотрудников.
	- вывести имена всех сотрудников, младше 30.
	- вывести имена всех сотрудников, получающих зарплату в рублях.

	* решение на Java
	* будет плюсом использование stream API
 */
	private static void task1() {

		List<Map<String, String>> list = new ArrayList<>();

		Map<String, String> row1 = new LinkedHashMap<>();
		row1.put("Имя", "Максим");
		row1.put("Возраст", "32");
		row1.put("Должность", "Middle java dev");
		row1.put("зарплата", "$ 1200");
		list.add(row1);

		Map<String, String> row2 = new LinkedHashMap<>();
		row2.put("Имя", "Иван");
		row2.put("Возраст", "25");
		row2.put("Должность", "Junior java dev");
		row2.put("зарплата", "50000 ₽");
		list.add(row2);

		Map<String, String> row3 = new LinkedHashMap<>();
		row3.put("Имя", "Мария");
		row3.put("Возраст", "35");
		row3.put("Должность", "Senior java automation QA");
		row3.put("зарплата", "160000 ₽");
		list.add(row3);

		Map<String, String> row4 = new LinkedHashMap<>();
		row4.put("Имя", "Петр");
		row4.put("Возраст", "28");
		row4.put("Должность", "Dev-ops");
		row4.put("зарплата", "$ 1700");
		list.add(row4);

		Map<String, String> row5 = new LinkedHashMap<>();
		row5.put("Имя", "Анна");
		row5.put("Возраст", "31");
		row5.put("Должность", "Middle functional tester");
		row5.put("зарплата", "€ 1100");
		list.add(row5);

		Map<String, String> row6 = new LinkedHashMap<>();
		row6.put("Имя", "Кирилл");
		row6.put("Возраст", "36");
		row6.put("Должность", "Senior java dev");
		row6.put("зарплата", "€ 2500");
		list.add(row6);

		Map<String, String> row7 = new LinkedHashMap<>();
		row7.put("Имя", "Дмитрий");
		row7.put("Возраст", "22");
		row7.put("Должность", "Junior java automation Q");
		row7.put("зарплата", "45000 ₽");
		list.add(row7);


		double averageAge = list.stream()
				.mapToInt(entry -> Integer.parseInt(entry.get("Возраст")))
				.average().getAsDouble();

		System.out.printf("Average age: %f%n", averageAge);


		int minAge = list.stream()
				.mapToInt(entry -> Integer.parseInt(entry.get("Возраст")))
				.min().getAsInt();

		System.out.printf("Min age: %f%n", averageAge);


		List<String> ruEmployees = list.stream()
				.filter(entry -> entry.get("зарплата").toString().trim().endsWith("₽"))
				.map(entry -> entry.get("Имя").toString())
				.toList();

		System.out.printf("Rus Employees : %s%n", ruEmployees);
	}

}


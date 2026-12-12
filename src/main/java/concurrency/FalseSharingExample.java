package concurrency;

import org.openjdk.jol.info.ClassLayout;

/**
 * FalseSharing это ситуация, когда два или более потоков интенсивно изменяют разные переменные,
 * которые физически расположены в одной строке кеша (обычно 64 байта). Из-за этого ядра CPU
 * вынуждены постоянно синхронизировать кеш, хотя логически потоки работают с независимыми данными.
 * <p>
 *     Для анализа объекта можно использовать:
 * <li> Java Object Layout (JOL)
 * <li> Perf C2C (Linux) - инструмент профилирования, который может обнаруживать конфликты строк кеша на аппаратном уровне.
 * Он показывает, какие именно строки кеша вызывают наибольшее количество cache misses из-за ложного разделения.
 * <li> https://jenkov.com/tutorials/java-concurrency/false-sharing.html
 * <li> https://www.baeldung.com/java-false-sharing-contended
 * <li> https://stackoverflow.com/questions/72674269/jdk-internal-vm-annotation-contended-didnt-work
 * <li> https://docs.oracle.com/en/java/javase/11/migrate/index.html#GUID-3A71ECEF-5FC5-46FE-9BA9-88CBFCE828CB
 * <li> https://en.wikipedia.org/wiki/Cache_coherence
 */
public class FalseSharingExample {

	public static void main(String[] args) throws Exception {
		test();
	}


	public static class Counter {
		public volatile long count2 = 0;
		public volatile long count1 = 0;
	}


	/**
	 * Аннотация @Contended над классом не добавляет padding к каждому полю по отдельности.
	 * Вместо этого она защищает весь объект целиком от пересечения с другими объектами, но не разделяет его собственные поля между собой.
	 * Чтобы @Contended защитил конкретные поля, аннотацию нужно ставить непосредственно над каждым из них.
	 * Аннотация над классом — это инструмент для изоляции целых объектов друг от друга, а не для разделения полей внутри одного объекта.
	 * <p>
	 * По умолчанию @Contended добавляет 128 байт padding'а (две кэш-линии по 64 байта) спереди и сзади защищаемого поля,
	 * даже если физическая линия равна 64 байтам. Это сделано намеренно: процессор может подтягивать
	 * в кэш соседние линии, и двойной запас предотвращает ложное разделение в таких сценариях.
	 * Это значение можно изменить через флаг {@code -XX:ContendedPaddingWidth}
	 * <p>
	 *  Для работы @Contended может потребоваться запуск JVM с флагом {@code -XX:-RestrictContended},
	 *  чтобы разрешить использование аннотации в пользовательском коде.
	 *  Также нужно указать компилятору:
	 *  {@code --enable-preview --add-exports java.base/jdk.internal.vm.annotation=ALL-UNNAMED}
	 */
	public static class CounterContended {

		@jdk.internal.vm.annotation.Contended
		public volatile long count2 = 0;

		@jdk.internal.vm.annotation.Contended
		public volatile long count1 = 0;
	}


	public static class CounterPadded {
		public volatile long count2 = 0;

		// Количество полей long рассчитывается так, чтобы суммарный размер «полезного» поля и padding'а
		// превысил размер кэш-линии. При этом важно учитывать заголовок объекта.
		// Базовый расчет для 64-байтовой линии: поле long в Java занимает 8 байт. Чтобы вытолкнуть следующее
		// полезное поле в новую линию, между ними нужно проложить 7 полей long (7 * 8 = 56 байт).
		// Вместе с 8 байтами самого защищаемого поля это дает 64 байта — ровно одну линию.
		// Для процессоров Apple Silicon (M-серии) этот параметр часто равен 128 байтам, поэтому потребуется уже 15 полей long
		long p1, p2, p3, p4, p5, p6, p7;

		public volatile long count1 = 0;
	}



	public static void test() throws InterruptedException {

		var counter1 = new CounterContended();
		var counter2 = counter1;

		// показывает реальное расположение полей объекта в памяти
		System.out.println(ClassLayout.parseClass(counter1.getClass()).toPrintable());


		long iterations = 100_000_000;

		Thread thread1 = new Thread(() -> {
			long startTime = System.currentTimeMillis();
			for(long i=0; i<iterations; i++) {
				counter1.count1++;
			}
			long endTime = System.currentTimeMillis();
			System.out.println("total time: " + (endTime - startTime));
		});

		Thread thread2 = new Thread(() -> {
			long startTime = System.currentTimeMillis();
			for(long i=0; i<iterations; i++) {
				counter2.count2++;
			}
			long endTime = System.currentTimeMillis();
			System.out.println("total time: " + (endTime - startTime));
		});


		thread1.start();
		thread2.start();

		thread1.join();
		thread2.join();
	}

}

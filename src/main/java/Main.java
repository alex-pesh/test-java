import javax.management.NotificationEmitter;
import java.io.IOException;
import java.lang.management.ManagementFactory;
import java.lang.management.MemoryMXBean;
import java.lang.management.MemoryPoolMXBean;
import java.nio.charset.StandardCharsets;
import java.nio.file.FileStore;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class Main<T> {

	private static Map<Integer, Object> cache = new ConcurrentHashMap<>();


	public static void main(String[] args) throws IOException {

//		for (int i = 1; i < 10e6; i++) {
//			cache.put(i, new String(STR."Data for cahe \{i}".getBytes(StandardCharsets.US_ASCII), StandardCharsets.US_ASCII));
//		}

//		for(;;);


//		FileStore fs = Files.getFileStore(Path.of("/home/alexander/VM.stringtable.txt"));
//		System.out.println(fs);

//		System.out.println(Boo.zoo);



		List<MemoryPoolMXBean>  pools = ManagementFactory.getMemoryPoolMXBeans();
		MemoryPoolMXBean pool = pools.get(5);
		pool.setUsageThreshold((long) (pool.getUsage().getMax() * 0.5));





		MemoryMXBean mbean = ManagementFactory.getMemoryMXBean();
		NotificationEmitter emitter = (NotificationEmitter) mbean;
		emitter.addNotificationListener((ntf, hb) -> {
					String type = ntf.getType();
					MemoryMXBean memoryMXBean = ManagementFactory.getMemoryMXBean();
					System.out.printf("%s%n%s%n", memoryMXBean.getHeapMemoryUsage(), memoryMXBean.getNonHeapMemoryUsage());
					System.out.println(ntf);
				},
				null, null);


		for (int i = 1; i < 10e6; i++) {
			cache.put(i, new String(STR."Data for cahe \{i}".getBytes(StandardCharsets.US_ASCII), StandardCharsets.US_ASCII));
		}

	}


	private static class Boo {
		static Boo instance = new Boo();
		static int zoo = 399;

		public Boo() {
			System.out.println("Boo is created");
		}
	}

}

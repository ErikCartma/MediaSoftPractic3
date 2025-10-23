// 1. Создание абстрактного класса Room (запрет создания объектов)
abstract class Room {
    private int roomNumber;
    private int maxPeople;
    private int pricePerNight;
    private boolean isBooked;

    // 2. Конструкторы
    public Room(int roomNumber, int maxPeople, int pricePerNight) {
        this.roomNumber = roomNumber;
        this.maxPeople = maxPeople;
        this.pricePerNight = pricePerNight;
        this.isBooked = false;
    }

    public Room(int roomNumber, int pricePerNight) {
        this(roomNumber, (int)(Math.random() * 4) + 1, pricePerNight);
    }

    // Геттеры и сеттеры
    public int getRoomNumber() { return roomNumber; }
    public int getMaxPeople() { return maxPeople; }
    public int getPricePerNight() { return pricePerNight; }
    public boolean isBooked() { return isBooked; }
    public void setBooked(boolean booked) { isBooked = booked; }

    @Override
    public String toString() {
        return getClass().getSimpleName() + "{" +
                "roomNumber=" + roomNumber +
                ", maxPeople=" + maxPeople +
                ", pricePerNight=" + pricePerNight +
                ", isBooked=" + isBooked +
                '}';
    }
}

// 3. Иерархия наследования согласно схеме

// EconomyRoom наследуется от Room
class EconomyRoom extends Room {
    public EconomyRoom(int roomNumber, int maxPeople, int pricePerNight) {
        super(roomNumber, maxPeople, pricePerNight);
    }

    public EconomyRoom(int roomNumber, int pricePerNight) {
        super(roomNumber, pricePerNight);
    }
}

// StandardRoom наследуется от Room  
class StandardRoom extends Room {
    public StandardRoom(int roomNumber, int maxPeople, int pricePerNight) {
        super(roomNumber, maxPeople, pricePerNight);
    }

    public StandardRoom(int roomNumber, int pricePerNight) {
        super(roomNumber, pricePerNight);
    }
}

// ProRoom - абстрактный класс (запрет создания объектов)
abstract class ProRoom extends Room {
    public ProRoom(int roomNumber, int maxPeople, int pricePerNight) {
        super(roomNumber, maxPeople, pricePerNight);
    }

    public ProRoom(int roomNumber, int pricePerNight) {
        super(roomNumber, pricePerNight);
    }
}

// LuxRoom наследуется от ProRoom
class LuxRoom extends ProRoom {
    public LuxRoom(int roomNumber, int maxPeople, int pricePerNight) {
        super(roomNumber, maxPeople, pricePerNight);
    }

    public LuxRoom(int roomNumber, int pricePerNight) {
        super(roomNumber, pricePerNight);
    }
}

// UltraLuxRoom наследуется от ProRoom
class UltraLuxRoom extends ProRoom {
    public UltraLuxRoom(int roomNumber, int maxPeople, int pricePerNight) {
        super(roomNumber, maxPeople, pricePerNight);
    }

    public UltraLuxRoom(int roomNumber, int pricePerNight) {
        super(roomNumber, pricePerNight);
    }
}

// 8. Кастомная непроверяемая ошибка
class RoomAlreadyBookedException extends RuntimeException {
    public RoomAlreadyBookedException(String message) {
        super(message);
    }
}

// 5. Параметризованный интерфейс
interface RoomService<T extends Room> {
    void clean(T room);
    void reserve(T room);
    void free(T room);
}

// 6, 7. Реализация интерфейса
class HotelService<T extends Room> implements RoomService<T> {

    @Override
    public void clean(T room) {
        System.out.println(room.getClass().getSimpleName() + " " + room.getRoomNumber() + " очищена");
    }

    @Override
    public void reserve(T room) {
        if (room.isBooked()) {
            throw new RoomAlreadyBookedException(
                    room.getClass().getSimpleName() + " " + room.getRoomNumber() + " уже забронирована!"
            );
        }
        room.setBooked(true);
        System.out.println(room.getClass().getSimpleName() + " " + room.getRoomNumber() + " забронирована");
    }

    @Override
    public void free(T room) {
        room.setBooked(false);
        System.out.println(room.getClass().getSimpleName() + " " + room.getRoomNumber() + " освобождена");
    }
}

// 9. Тестирование
public class Main {
    public static void main(String[] args) {
        // Создание сервиса
        HotelService<Room> hotelService = new HotelService<>();

        // Создание комнат всех типов согласно иерархии
        EconomyRoom economyRoom = new EconomyRoom(101, 800);
        StandardRoom standardRoom = new StandardRoom(102, 1200);
        LuxRoom luxRoom = new LuxRoom(201, 2500);
        UltraLuxRoom ultraLuxRoom = new UltraLuxRoom(301, 5000);

        // Тестирование сервиса для всех типов комнат
        System.out.println("=== Тестирование EconomyRoom ===");
        testRoomService(hotelService, economyRoom);

        System.out.println("\n=== Тестирование StandardRoom ===");
        testRoomService(hotelService, standardRoom);

        System.out.println("\n=== Тестирование LuxRoom ===");
        testRoomService(hotelService, luxRoom);

        System.out.println("\n=== Тестирование UltraLuxRoom ===");
        testRoomService(hotelService, ultraLuxRoom);

        // Тестирование исключения при двойном бронировании
        System.out.println("\n=== Тестирование исключения ===");
        try {
            hotelService.reserve(economyRoom);
            hotelService.reserve(economyRoom); // Попытка двойного бронирования
        } catch (RoomAlreadyBookedException e) {
            System.out.println("Поймано исключение: " + e.getMessage());
        }

        // Демонстрация полной иерархии
        System.out.println("\n=== Демонстрация всех комнат ===");
        Room[] allRooms = {economyRoom, standardRoom, luxRoom, ultraLuxRoom};
        for (Room room : allRooms) {
            System.out.println(room);
        }
    }

    private static void testRoomService(HotelService<Room> service, Room room) {
        System.out.println("До операций: " + room);

        service.clean(room);
        service.reserve(room);
        System.out.println("После бронирования: " + room.isBooked());

        service.free(room);
        System.out.println("После освобождения: " + room.isBooked());
    }
}
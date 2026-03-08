import java.util.*;

interface IMediator {
    void sendMessage(String msg, User sender);
    void sendPrivateMessage(String msg, User sender, String recipientName);
    void addUser(User user);
    void removeUser(User user);
}

class ChatRoom implements IMediator {
    private List<User> users = new ArrayList<>();

    @Override
    public void addUser(User user) {
        if (!users.contains(user)) {
            users.add(user);
            notifyAllUsers("Пользователь " + user.getName() + " присоединился к чату.", user);
        }
    }

    @Override
    public void removeUser(User user) {
        if (users.remove(user)) {
            notifyAllUsers("Пользователь " + user.getName() + " покинул чат.", user);
        }
    }

    @Override
    public void sendMessage(String msg, User sender) {
        if (!users.contains(sender)) {
            System.out.println("Ошибка: пользователь " + sender.getName() + " не в чате.");
            return;
        }
        for (User user : users) {
            if (user != sender) {
                user.receiveMessage(msg, sender);
            }
        }
    }

    @Override
    public void sendPrivateMessage(String msg, User sender, String recipientName) {
        if (!users.contains(sender)) {
            System.out.println("Ошибка: пользователь " + sender.getName() + " не в чате.");
            return;
        }
        User recipient = findUserByName(recipientName);
        if (recipient == null) {
            System.out.println("Ошибка: пользователь " + recipientName + " не найден в чате.");
            return;
        }
        recipient.receivePrivateMessage(msg, sender);
    }

    private User findUserByName(String name) {
        for (User user : users) {
            if (user.getName().equals(name)) {
                return user;
            }
        }
        return null;
    }

    private void notifyAllUsers(String notification, User excludeUser) {
        for (User user : users) {
            if (user != excludeUser) {
                user.receiveNotification(notification);
            }
        }
    }
}

class User {
    private String name;
    private IMediator mediator;

    public User(String name, IMediator mediator) {
        this.name = name;
        this.mediator = mediator;
    }

    public String getName() { return name; }

    public void joinChat() {
        mediator.addUser(this);
    }

    public void leaveChat() {
        mediator.removeUser(this);
    }

    public void sendMessage(String msg) {
        System.out.println(name + " (всем): " + msg);
        mediator.sendMessage(msg, this);
    }

    public void sendPrivateMessage(String msg, String recipientName) {
        System.out.println(name + " -> " + recipientName + ": " + msg);
        mediator.sendPrivateMessage(msg, this, recipientName);
    }

    public void receiveMessage(String msg, User sender) {
        System.out.println(name + " получил от " + sender.getName() + ": " + msg);
    }

    public void receivePrivateMessage(String msg, User sender) {
        System.out.println(name + " получил личное сообщение от " + sender.getName() + ": " + msg);
    }

    public void receiveNotification(String notification) {
        System.out.println(name + " уведомление: " + notification);
    }
}

public class Main {
    public static void main(String[] args) {
        ChatRoom chatRoom = new ChatRoom();

        User alice = new User("Alice", chatRoom);
        User bob = new User("Bob", chatRoom);
        User charlie = new User("Charlie", chatRoom);

        alice.joinChat();
        bob.joinChat();

        System.out.println("\n=== Отправка сообщения от Alice всем ===");
        alice.sendMessage("Привет всем!");

        System.out.println("\n=== Личное сообщение от Bob к Alice ===");
        bob.sendPrivateMessage("Привет, Алиса!", "Alice");

        System.out.println("\n=== Charlie присоединяется ===");
        charlie.joinChat();

        System.out.println("\n=== Charlie отправляет сообщение всем ===");
        charlie.sendMessage("Всем привет от Charlie!");

        System.out.println("\n=== Bob покидает чат ===");
        bob.leaveChat();

        System.out.println("\n=== Alice пытается отправить личное сообщение Bob (он покинул) ===");
        alice.sendPrivateMessage("Ты где?", "Bob");

        System.out.println("\n=== Попытка отправить сообщение от пользователя не в чате ===");
        User eve = new User("Eve", chatRoom);
        eve.sendMessage("Я тут?");
    }
}
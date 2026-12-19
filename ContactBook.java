import java.util.*;

/**
 * DSA Project: Contact Book
 * Data structures used:
 *  - HashMap  : O(1) lookup of a contact by phone number
 *  - Trie     : fast prefix search (auto-suggest) on contact names
 *  - ArrayList + Collections.sort : sorted listing of all contacts
 *  - Stack    : undo of the last delete operation
 */
public class ContactBook {

    // ---------- Contact ----------
    static class Contact {
        String name;
        String phone;
        String email;

        Contact(String name, String phone, String email) {
            this.name = name;
            this.phone = phone;
            this.email = email;
        }

        @Override
        public String toString() {
            return String.format("%-20s %-15s %s", name, phone, email);
        }
    }

    // ---------- Trie (for name prefix search) ----------
    static class TrieNode {
        Map<Character, TrieNode> children = new HashMap<>();
        List<String> phones = new ArrayList<>(); // phones of contacts whose name ends here
    }

    static class Trie {
        private final TrieNode root = new TrieNode();

        void insert(String name, String phone) {
            TrieNode cur = root;
            for (char c : name.toLowerCase().toCharArray()) {
                cur = cur.children.computeIfAbsent(c, k -> new TrieNode());
            }
            cur.phones.add(phone);
        }

        void remove(String name, String phone) {
            TrieNode cur = root;
            for (char c : name.toLowerCase().toCharArray()) {
                cur = cur.children.get(c);
                if (cur == null) return;
            }
            cur.phones.remove(phone);
        }

        List<String> startsWith(String prefix) {
            TrieNode cur = root;
            for (char c : prefix.toLowerCase().toCharArray()) {
                cur = cur.children.get(c);
                if (cur == null) return Collections.emptyList();
            }
            List<String> result = new ArrayList<>();
            collect(cur, result);
            return result;
        }

        private void collect(TrieNode node, List<String> out) {
            out.addAll(node.phones);
            for (TrieNode child : node.children.values()) {
                collect(child, out);
            }
        }
    }

    // ---------- Book ----------
    private final Map<String, Contact> byPhone = new HashMap<>();
    private final Trie nameIndex = new Trie();
    private final Deque<Contact> deleted = new ArrayDeque<>(); // stack for undo

    boolean add(String name, String phone, String email) {
        if (byPhone.containsKey(phone)) return false;
        Contact c = new Contact(name, phone, email);
        byPhone.put(phone, c);
        nameIndex.insert(name, phone);
        return true;
    }

    Contact findByPhone(String phone) {
        return byPhone.get(phone);
    }

    List<Contact> searchByPrefix(String prefix) {
        List<Contact> list = new ArrayList<>();
        for (String phone : nameIndex.startsWith(prefix)) {
            list.add(byPhone.get(phone));
        }
        list.sort(Comparator.comparing(c -> c.name.toLowerCase()));
        return list;
    }

    boolean delete(String phone) {
        Contact c = byPhone.remove(phone);
        if (c == null) return false;
        nameIndex.remove(c.name, c.phone);
        deleted.push(c);
        return true;
    }

    boolean undoDelete() {
        if (deleted.isEmpty()) return false;
        Contact c = deleted.pop();
        return add(c.name, c.phone, c.email);
    }

    boolean update(String phone, String newName, String newEmail) {
        Contact c = byPhone.get(phone);
        if (c == null) return false;
        nameIndex.remove(c.name, phone);
        c.name = newName;
        c.email = newEmail;
        nameIndex.insert(newName, phone);
        return true;
    }

    List<Contact> listAllSorted() {
        List<Contact> list = new ArrayList<>(byPhone.values());
        list.sort(Comparator.comparing(c -> c.name.toLowerCase()));
        return list;
    }

    // ---------- Console UI ----------
    private static void printList(List<Contact> list) {
        if (list.isEmpty()) {
            System.out.println("No contacts found.");
            return;
        }
        System.out.println(String.format("%-20s %-15s %s", "NAME", "PHONE", "EMAIL"));
        System.out.println("-".repeat(55));
        for (Contact c : list) System.out.println(c);
    }

    public static void main(String[] args) {
        ContactBook book = new ContactBook();
        Scanner sc = new Scanner(System.in);

        while (true) {
            System.out.println("\n===== CONTACT BOOK =====");
            System.out.println("1. Add contact");
            System.out.println("2. Search by name prefix");
            System.out.println("3. Find by phone number");
            System.out.println("4. Update contact");
            System.out.println("5. Delete contact");
            System.out.println("6. Undo last delete");
            System.out.println("7. List all (sorted)");
            System.out.println("0. Exit");
            System.out.print("Choose: ");
            String choice = sc.nextLine().trim();

            switch (choice) {
                case "1": {
                    System.out.print("Name : ");
                    String name = sc.nextLine().trim();
                    System.out.print("Phone: ");
                    String phone = sc.nextLine().trim();
                    System.out.print("Email: ");
                    String email = sc.nextLine().trim();
                    if (name.isEmpty() || phone.isEmpty()) {
                        System.out.println("Name and phone are required.");
                    } else if (book.add(name, phone, email)) {
                        System.out.println("Contact added.");
                    } else {
                        System.out.println("A contact with this phone already exists.");
                    }
                    break;
                }
                case "2": {
                    System.out.print("Enter name prefix: ");
                    printList(book.searchByPrefix(sc.nextLine().trim()));
                    break;
                }
                case "3": {
                    System.out.print("Enter phone: ");
                    Contact c = book.findByPhone(sc.nextLine().trim());
                    printList(c == null ? Collections.emptyList() : List.of(c));
                    break;
                }
                case "4": {
                    System.out.print("Phone of contact to update: ");
                    String phone = sc.nextLine().trim();
                    System.out.print("New name : ");
                    String name = sc.nextLine().trim();
                    System.out.print("New email: ");
                    String email = sc.nextLine().trim();
                    System.out.println(book.update(phone, name, email) ? "Updated." : "Contact not found.");
                    break;
                }
                case "5": {
                    System.out.print("Phone of contact to delete: ");
                    System.out.println(book.delete(sc.nextLine().trim()) ? "Deleted." : "Contact not found.");
                    break;
                }
                case "6":
                    System.out.println(book.undoDelete() ? "Restored last deleted contact." : "Nothing to undo.");
                    break;
                case "7":
                    printList(book.listAllSorted());
                    break;
                case "0":
                    System.out.println("Bye!");
                    return;
                default:
                    System.out.println("Invalid choice.");
            }
        }
    }
}

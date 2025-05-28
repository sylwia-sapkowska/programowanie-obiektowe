public class Main {
    public static void main(String[] args) {
        BST<Integer> bst = new BST<>();
        bst.insert(10);
        bst.insert(5);
        bst.insert(15);
        bst.insert(3);
        bst.insert(7);
        bst.insert(12);
        bst.insert(18);

        System.out.println("In-order for integers:");
        System.out.println(bst.toString());

        BST<Hour> godzinyBST = new BST<>();
        godzinyBST.insert(new Hour(10, 30));
        godzinyBST.insert(new Hour(9, 15));
        godzinyBST.insert(new Hour(12, 0));
        godzinyBST.insert(new Hour(21, 37));
        godzinyBST.insert(new Hour(23, 59));

        System.out.println("In-order for hours:");
        System.out.println(godzinyBST.toString());
    }
}
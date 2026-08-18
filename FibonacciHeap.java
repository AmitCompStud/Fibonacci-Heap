/**
 * Student1: לירון שוחט, 216261099, lironshohat
Student2: עמית סביליה, amitseviliya, 213146673
Student3: עמית יצחק פריגת, 215095720, amityitzhakp
 */


import java.util.*;
import java.util.stream.IntStream;




/**
 * FibonacciHeap
 *
 * An implementation of Fibonacci heap over positive integers.
 *
 */
public class FibonacciHeap
{
  public class HeapNode {
    int key;
    String info;

    HeapNode child;
    HeapNode next;
    HeapNode prev;
    HeapNode parent;

    int rank;
    int marked;

    public HeapNode(int key, String info) {
        this.key = key;
        this.info = info;
        this.child = null;
        this.parent = null;
        this.marked=0;
        this.rank = 0;

        // Self-referencing for circular doubly linked list
        this.next = this;
        this.prev = this;
    }
    

    public int getKey() {
        return key;
    }

    public String getInfo() {
        return info;
    }

    public int getRank() {
        return rank;
    }

    public boolean hasChildren() {
        return child != null;
    }

    @Override
    public String toString() {
        return "HeapNode(key=" + key + ", info=\"" + info + "\")";
    }
}

	private HeapNode min;
    private int size;
    private int totalCuts;
    private int totalLinks;
    private int numTrees;
	private int c;  // tuning constant (>= 2)
	
	/**
	 *
	 * Constructor to initialize an empty heap.
	 * pre: c >= 2.
	 *
	 */
	public FibonacciHeap(int c)
	{
		if (c < 2) throw new IllegalArgumentException("Parameter c must be ≥ 2.");
        	this.c = c;
        this.min = null;
        this.size = 0;
        this.totalCuts = 0;
        this.totalLinks = 0;
        this.numTrees=0;
	}

	/**
	 * 
	 * pre: key > 0
	 *
	 * Insert (key,info) into the heap and return the newly generated HeapNode.
	 *
	 */
	public HeapNode insert(int key, String info) 
	{    
		HeapNode node = new HeapNode(key, info);
		min  = mergeLists(min,node);
		size++;
        numTrees++;
        return node;
	}

	/**
	 * 
	 * Return the minimal HeapNode, null if empty.
	 *
	 */
	public HeapNode findMin()
	{
		return min;
	}

	/**
	 * 
	 * Delete the minimal item.
	 * Return the number of links.
	 *
	 */
	public int deleteMin()
	{
		int links=0;
		if (min == null) 
			return 0;

        HeapNode oldMin = min;

        // Promote children to root list
        if (min.child != null) {
            HeapNode current = min.child;
            do {
                current.parent = null;
                current = current.next;
                numTrees++;
				current.marked=0;
            } while (current != min.child);
            min = mergeLists(min, min.child);
        }

        // Remove min from root list
		HeapNode next  = oldMin.next;
        removeFromList(oldMin);
        numTrees--;
        
        if (oldMin == next) {
            min = null;
        } else {
            min = findMinInList(next);
            links = consolidate();
        }

        size--;
        
		//System.out.println("the min is: "+min.key);
		return links;

	}
	private HeapNode findMinInList(HeapNode start) {
    if (start == null) return null;

    HeapNode minNode = start;
    HeapNode current = start.next;

    while (current != start) {
        if (current.key < minNode.key) {
            minNode = current;
        }
        current = current.next;
    }

    return minNode;
}
	
	private int consolidate() {
	int links=0;
       // Use ArrayList that grows dynamically
    ArrayList<HeapNode> A = new ArrayList<>();

    // Collect all root nodes in a list first to avoid concurrent modification
    List<HeapNode> rootList = new ArrayList<>();
    HeapNode current = min;
    if (current != null) {
        do {
            rootList.add(current);
            current = current.next;
        } while (current != min);
    }

    for (HeapNode w : rootList) {
        HeapNode x = w;
        int d = x.rank;

        // Ensure A has enough room
        while (A.size() <= d) {
            A.add(null);
        }

        while (A.get(d) != null) {
            HeapNode y = A.get(d);
            if (x.key > y.key) {
                HeapNode temp = x;
                x = y;
                y = temp;
            }
			links++;

            numTrees--;
            link(y, x);  // Make y a child of x
            A.set(d, null);
            d++;

            while (A.size() <= d) {
                A.add(null);
            }
        }

        A.set(d, x);
		
    }

    // Reconstruct the root list from A
    min = null;
    for (HeapNode node : A) {
        if (node != null) {
            node.prev = node.next = node;
            node.parent = null;
            min = mergeLists(min, node);
        }
    }
	return links;
    }
private void link(HeapNode y, HeapNode x) {
    removeFromList(y);
    y.parent = x;

    if (x.child == null) {
        x.child = y;
        y.next = y.prev = y;
    } else {
        y.next = x.child;
        y.prev = x.child.prev;
        x.child.prev.next = y;
        x.child.prev = y;
    }

    x.rank++;
    totalLinks++;
}

	/**
	 * 
	 * pre: 0<diff<x.key
	 * 
	 * Decrease the key of x by diff and fix the heap.
	 * Return the number of cuts.
	 * 
	 */
	public int decreaseKey(HeapNode x, int diff) 
	{    
		int cuts=0;

        x.key -= diff;
        HeapNode parent = x.parent;

        if (parent != null && x.key < parent.key) {
            cut(x, parent);
			cuts++;
            cuts+=cascadingCut(parent, cuts);
            
        }

        if (x.key < min.key) {
            min = x;
		}
		return cuts;
	}
	 private void cut(HeapNode x, HeapNode y) {
		
		x.marked=0;
        y.rank--;
        if (y.child == x) {
            if (x.next != x) {
                y.child = x.next;
            } else {
                y.child = null;
            }
        }

        removeFromList(x);
        x.parent = null;
        x.prev = x.next = x;
        min = mergeLists(min, x);
        numTrees++;
        totalCuts++;
    }
	    private int cascadingCut(HeapNode y, int cuts) {
        HeapNode z = y.parent;
        if (z != null) {
			z.marked++;
			if(z.marked==c && z.parent!=null){
            	cut(y, z);
				cuts++;
            	cuts = cascadingCut(z,cuts);
			}
        }
		return cuts;
		
    }

	/**
	 * 
	 * Delete the x from the heap.
	 * Return the number of links.
	 *
	 */
	public int delete(HeapNode x) 
	{    if (x==null || min==null)
            return 0;
		int links;
		decreaseKey(x,Integer.MAX_VALUE-x.getKey());
        links = deleteMin();
		return links;
	}


	/**
	 * 
	 * Return the total number of links.
	 * 
	 */
	public int totalLinks()
	{
		return totalLinks; // should be replaced by student code
	}


	/**
	 * 
	 * Return the total number of cuts.
	 * 
	 */
	public int totalCuts()
	{
		return totalCuts; // should be replaced by student code
	}


	/**
	 * 
	 * Meld the heap with heap2
	 *
	 */
	public void meld(FibonacciHeap heap2)
	{
		if (heap2.min != null) {
            min = mergeLists(min, heap2.min);
            size += heap2.size;
			totalCuts+=heap2.totalCuts;
			totalLinks+=heap2.totalLinks;
            this.numTrees += heap2.numTrees;
        }
        // heap2 is now logically destroyed
        heap2.min = null;
        heap2.size = 0;  		
	}

	/**
	 * 
	 * Return the number of elements in the heap
	 *   
	 */
	public int size()
	{
		return size; // should be replaced by student code
	}


	/**
	 * 
	 * Return the number of trees in the heap.
	 * 
	 */
	public int numTrees()
	{
		return numTrees;
	}
	// === Utilities ===

    private HeapNode mergeLists(HeapNode a, HeapNode b) {
        if (a == null) return b;
        if (b == null) return a;

        // Connect b between a and a.next
        HeapNode aNext = a.next;
        HeapNode bPrev = b.prev;

        a.next = b;
        b.prev = a;
        aNext.prev = bPrev;
        bPrev.next = aNext;

        return (a.key < b.key) ? a : b;
    }

    private void removeFromList(HeapNode node) {
        if (node.next == node) return;

        node.prev.next = node.next;
        node.next.prev = node.prev;
        node.next = node;
        node.prev = node;
    }
	public void printHeap() {
    if (min == null) {
        System.out.println("Fibonacci Heap is empty.");
        return;
    }

    System.out.println("Fibonacci Heap:");
    printTree(min, 0);
}

private void printTree(HeapNode start, int depth) {
    if (start == null) return;

    HeapNode current = start;
    do {
        for (int i = 0; i < depth; i++) System.out.print("  ");
        System.out.println("- " + current.key + " (" + current.info + "), rank=" + current.rank);
        if (current.child != null) {
            printTree(current.child, depth + 1);
        }
        current = current.next;
    } while (current != start);
}

}


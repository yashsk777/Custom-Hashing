import java.util.LinkedList;  
4	import java.util.ArrayList; //ONLY use for return value of getValues method 
5	import java.util.Iterator; 
6	import java.util.NoSuchElementException; 
7	 
8	/** 
9	 * A HashMap implementation using separate chaining with LinkedLists.<br> 
10	 *  
11	 * - Stores Integer keys and String values. <br> 
12	 * - Uses a hash function with compression: ((A * key + B) % P) % table.length<br> 
13	 * - Rehashes when the average chain length exceeds a threshold.<br> 
14	 * - Does not allow duplicate keys (updates value instead), and keys must be 4-digit integers from 1000 (inclusive) to 9999 (inclusive).<br> 
15	 * - Does not allows null values.<br> 
16	 * - Uses an initial size of 2 to encourage collisions.<br> 
17	 * - Since keys are 4-digit numbers,  integer overflow is not a concern.<br> 
18	 */ 
19	public class ChainedHashMap implements Iterable<ChainedHashMap.Entry> { 
20	     
21	    /** A large prime number for hashing */ 
22	    private static final int P = 104729; 
23	    /** Large prime multiplier for hashing */ 
24	    private static final int A = 2347; 
25	    /** Large prime offset for hashing */ 
26	    private static final int B = 7919; 
27	 
28	    /** Initial size of the hash table */ 
29	    private static final int INITIAL_SIZE = 2; 
30	    /** Threshold for rehashing: when avg chain length exceeds this, we rehash */ 
31	    private static final int RESIZE_THRESHOLD = 3; 
32	    /** Prime sizes for resizing */ 
33	    private static final int[] PRIMES = {2, 5, 11, 23, 47, 97, 197, 397}; 
34	 
35	    /** The hash table, where each index contains a linked list of entries */ 
36	    private LinkedList<Entry>[] table; 
37	    /** The number of key-value pairs stored */ 
38	    private int size; 
39	    /** The index of the current prime in PRIMES */ 
40	    private int primeIndex; 
41	 
42	    /** 
43	     * Entry class for storing key-value pairs in the linked list.<br> 
44	     * Do NOT MAKE ANY CHANGES to  public static class Entry 
45	     */ 
46	    public static class Entry { 
47	        int key; 
48	        String value; 
49	         
50	        Entry(int key, String value) { 
51	            this.key = key; 
52	            this.value = value; 
53	        } 
54	        public int getKey() {  //used for testing only.  NOT needed in code you write 
55	            return key; 
56	        } 
57	    } 
58	     
59	    @SuppressWarnings("unchecked") 
60	        public ChainedHashMap() { 
61	        table = new LinkedList[INITIAL_SIZE]; 
62	        for (int i = 0; i < table.length; i++) { 
63	            table[i] = new LinkedList<>(); 
64	        } 
65	        size = 0; 
66	        primeIndex = 0; 
67	    } 
68	    //Hashes using the given formula 
69	    private int hash(int key) { 
70	        return ((A * key + B) % P) % table.length; 
71	    } 
72	    //Returns size 
73	    public int getSize() { 
74	        return size; 
75	    } 
76	    //Returns table length 
77	    public int getTableLength() { 
78	        return table.length; 
79	    } 
80	    //Returns true if key is within the given range, false otherwise 
81	    private boolean isValidKey(int key) { 
82	        return (key >= 1000 && key <= 9999); 
83	    } 
84	    //Inserts a key and a value while checking if the parameters are valid 
85	    public void put(int key, String value) { 
86	        if (!isValidKey(key)) { 
87	                throw new IllegalArgumentException("Key has to be a 4 digit number"); 
88	        } 
89	        if (value == null) { 
90	                throw new IllegalArgumentException("Value cannot be null"); 
91	        } 
92	 
93	        int index = hash(key); 
94	        LinkedList<Entry> bucket = table[index]; 
95	 
96	        for (Entry entries : bucket) { 
97	            if (entries.key == key) { 
98	                entries.value = value; 
99	                return; 
100	            } 
101	        } 
102	 
103	        bucket.add(new Entry(key, value)); 
104	        size++; 
105	        //Rehashes if the size exceeds the threshold 
106	        if ((double) size / table.length > RESIZE_THRESHOLD) { 
107	            rehash(); 
108	        } 
109	    } 
110	    //Returns the String of a valid key 
111	    public String get(int key) { 
112	        if (!isValidKey(key)) { 
113	                throw new IllegalArgumentException("Key has to be a 4 digit number"); 
114	        } 
115	        int index = hash(key); 
116	        for (Entry entries : table[index]) { 
117	            if (entries.key == key) { 
118	                return entries.value; 
119	            } 
120	        } 
121	        return null; 
122	    } 
123	    //Returns true if the valid key is present, false otherwise 
124	    public boolean containsKey(int key) { 
125	        if (!isValidKey(key)) { 
126	                throw new IllegalArgumentException("Key has to be a 4 digit number"); 
127	        } 
128	        int index = hash(key); 
129	        for (Entry entries : table[index]) { 
130	            if (entries.key == key) { 
131	                return true; 
132	            } 
133	        } 
134	        return false; 
135	    } 
136	    //Returns an ArrayList of all the values that map to the requested value 
137	    public ArrayList<Integer> getValues(String target) { 
138	        if (target == null) { 
139	                throw new IllegalArgumentException("Target cannot be null"); 
140	        } 
141	        ArrayList<Integer> matched = new ArrayList<>(); 
142	        for (LinkedList<Entry> bucket : table) { 
143	            for (Entry entries : bucket) { 
144	                if (target.equals(entries.value)) { 
145	                    matched.add(entries.key); 
146	                } 
147	            } 
148	        } 
149	        return matched; 
150	    } 
151	    //Removes the valid requested key 
152	    public void remove(int key) { 
153	        if (!isValidKey(key)) { 
154	                throw new IllegalArgumentException("Key must be 4-digit"); 
155	        } 
156	        int index = hash(key); 
157	        Iterator<Entry> iterator = table[index].iterator(); 
158	        while (iterator.hasNext()) { 
159	            Entry entries = iterator.next(); 
160	            if (entries.key == key) { 
161	                iterator.remove(); 
162	                size--; 
163	                return; 
164	            } 
165	        } 
166	    } 
167	    //Rehashes all elements to the next prime size while resizing the table 
168	    @SuppressWarnings("unchecked") 
169	        private void rehash() { 
170	        //Returns if it has reached the last prime value 
171	        if (primeIndex > PRIMES.length) { 
172	                return; 
173	        } else { 
174	                primeIndex++; 
175	        } 
176	        int tempSize = PRIMES[primeIndex]; 
177	        LinkedList<Entry>[] originalTable = table; 
178	 
179	        table = new LinkedList[tempSize]; 
180	        for (int i = 0; i < tempSize; i++) { 
181	            table[i] = new LinkedList<>(); 
182	        } 
183	 
184	        size = 0; 
185	        for (LinkedList<Entry> bucket : originalTable) { 
186	            for (Entry entry : bucket) { 
187	                put(entry.key, entry.value); 
188	            } 
189	        } 
190	    } 
191	    //Returns a formatted string of the table representation 
192	    public String toString() { 
193	        StringBuilder tableRep = new StringBuilder(); 
194	        for (int i = 0; i < table.length; i++) { 
195	            tableRep.append(i).append(" -> "); 
196	            for (Entry entry : table[i]) { 
197	                tableRep.append("(").append(entry.key).append(", ").append(entry.value).append(") "); 
198	            } 
199	            tableRep.append("\n"); 
200	        } 
201	        return tableRep.toString(); 
202	    } 
203	    //Iterator for the buckets 
204	    public Iterator<Entry> iterator() { 
205	        return new Iterator<Entry>() { 
206	            Iterator<Entry> bucketIterator = table[0].iterator(); 
207	            int bucketIndex = 0; 
208	 
209	            public boolean hasNext() { 
210	                while (!bucketIterator.hasNext() && bucketIndex + 1 < table.length) { 
211	                    bucketIndex++; 
212	                    bucketIterator = table[bucketIndex].iterator(); 
213	                } 
214	                return bucketIterator.hasNext(); 
215	            } 
216	 
217	            public Entry next() { 
218	                while (!bucketIterator.hasNext() && bucketIndex + 1 < table.length) { 
219	                    bucketIndex++; 
220	                    bucketIterator = table[bucketIndex].iterator(); 
221	                } 
222	                if (!bucketIterator.hasNext()) { 
223	                    throw new NoSuchElementException("No more elements"); 
224	                } 
225	                return bucketIterator.next(); 
226	            } 
227	        }; 
228	    } 
229	     
230	} 

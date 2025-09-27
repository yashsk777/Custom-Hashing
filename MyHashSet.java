/** 
4	 * A simple implementation of a HashSet using open addressing with linear probing.<br> 
5	 * This HashSet works specifically with Strings.<br> 
6	 *  
7	 * It enforces the following constraints:<br> 
8	 * - Strings must not be null, no longer than 5 characters, and only use a to z, otherwise an exception is thrown.<br> 
9	 * - A custom hash code function uses hash codes based on the prime number 19.<br> 
10	 * - The initial size of the table is 2, and it dynamically resizes to the next prime when necessary.<br> 
11	 *  
12	 * <p> 
13	 * The set uses open addressing and linear probing for collision resolution.<br> 
14	 * When the load factor is >= a customized threshold (default is 0.75), the table is rehashed to a larger prime size.</p> 
15	 *  
16	 * <p> 
17	 * This class ensures that the set operates efficiently and does not allow duplicate entries. 
18	 * </p> 
19	 */ 
20	public class MyHashSet { 
21	 
22	    private static final String DELETED = "DELETED";  // Sentinel for deleted entries 
23	    private static final String EMPTY = null;         // Sentinel for empty entries 
24	     
25	    // Array of primes for resizing the hash table 
26	    // These primes are chosen to ensure that the table size grows by a "double prime" strategy. 
27	    private static final int[] PRIMES = {2, 5, 11, 23, 47, 97, 197, 397, 797, 1597}; 
28	     
29	    private String[] table;      // The actual table where the strings are stored 
30	    private int size;            // The current number of elements in the set 
31	    private int primeIndex;      // Index of the current prime number used for table size 
32	    private double loadFactorThreshold;  // The threshold at which to rehash the table 
33	     
34	    public MyHashSet() { 
35	        this.primeIndex = 0; 
36	        this.table = new String[PRIMES[primeIndex]]; 
37	        this.size = 0; 
38	        this.loadFactorThreshold = 0.75; 
39	    } 
40	    //Sets the threshold if the input matches one of the predetermined values 
41	    public void setLoadFactorThreshold(double threshold) { 
42	        if (threshold == 0.45 || threshold == 0.60 || threshold == 0.75 || threshold == 0.85) { 
43	            this.loadFactorThreshold = threshold; 
44	        } else { 
45	            throw new IllegalArgumentException("Invalid threshold"); 
46	        } 
47	    } 
48	    //Gets the load factor based on the number of elements and the table size 
49	    public double getLoadFactor() { 
50	        return size / (double) table.length; 
51	    } 
52	    //Returns a formatted string for the representation of a hash set 
53	    public String toString() { 
54	        StringBuilder hashRep = new StringBuilder(); 
55	        for (int i = 0; i < table.length; i++) { 
56	                hashRep.append("Index ").append(i).append(": "); 
57	            if (table[i] == null) { 
58	                hashRep.append("null"); 
59	            } else { 
60	                hashRep.append(table[i]); 
61	            } 
62	            hashRep.append("\n"); 
63	        } 
64	        return hashRep.toString(); 
65	    } 
66	    //Returns true if the given key is valid, false otherwise 
67	    private boolean isValidKey(String key) { 
68	        if (key == null || key.length() > 5) { 
69	                return false; 
70	        } 
71	        for (int i = 0; i < key.length(); i++) { 
72	            char c = key.charAt(i); 
73	            if (c < 'a' || c > 'z') { 
74	                return false; 
75	            } 
76	        } 
77	        return true; 
78	    } 
79	    //Returns the hash code of the given key based on the current hashing equation 
80	    public int myHashCode(String key) { 
81	        if (!isValidKey(key)) { 
82	                throw new IllegalArgumentException("Invalid key"); 
83	        } 
84	        int prime = 19; 
85	        int hash = 0; 
86	        for (int i = 0; i < key.length(); i++) { 
87	            hash = hash * prime + key.charAt(i); 
88	        } 
89	        return hash; 
90	    } 
91	    //Hash function that uses compression to identify the proper index 
92	    private int hash(String key) { 
93	        int hashCode = myHashCode(key); 
94	        return hashCode % table.length; 
95	    } 
96	    //Adds a key to the hash set 
97	    public void add(String key) { 
98	        if (!isValidKey(key)) { 
99	                throw new IllegalArgumentException("Invalid key"); 
100	        } 
101	        int index = hash(key); 
102	        int recentlyDeleted = -1; 
103	        for (int i = 0; i < table.length; i++) { 
104	            int probe = (index + i) % table.length; 
105	            //Returns if the key already exists 
106	            if (table[probe] != null && !table[probe].equals(DELETED) && table[probe].equals(key)) { 
107	                return; 
108	            } 
109	            String current = table[probe]; 
110	            if (DELETED.equals(current) && recentlyDeleted == -1) { 
111	                recentlyDeleted = probe; 
112	            } else if (current == EMPTY) { 
113	                if (recentlyDeleted != -1) { 
114	                    table[recentlyDeleted] = key; 
115	                } else { 
116	                    table[probe] = key; 
117	                } 
118	                size++; 
119	                //Rehashes if threshold is exceeded 
120	                if (getLoadFactor() >= loadFactorThreshold) { 
121	                    rehash(); 
122	                } 
123	                return; 
124	            } 
125	        } 
126	    } 
127	    //Removes the key from the hash set 
128	    public void remove(String key) { 
129	        if (!isValidKey(key)) { 
130	                throw new IllegalArgumentException("Invalid key"); 
131	        } 
132	        int index = hash(key); 
133	        for (int i = 0; i < table.length; i++) { 
134	            int probe = (index + i) % table.length; 
135	            String current = table[probe]; 
136	            if (current == EMPTY) { 
137	                return; 
138	            } 
139	            if (key.equals(current)) { 
140	                table[probe] = DELETED; 
141	                size--; 
142	                return; 
143	            } 
144	        } 
145	    } 
146	    //Rehashes the tables and adjusts the table size to the next prime number 
147	    private void rehash() { 
148	        if (primeIndex > PRIMES.length) { 
149	            throw new IllegalStateException("Maximum space reached"); 
150	        } 
151	 
152	        primeIndex++; 
153	        String[] orginalTable = table; 
154	        table = new String[PRIMES[primeIndex]]; 
155	        size = 0; 
156	        for (String key : orginalTable) { 
157	            if (key != null && !key.equals(DELETED)) { 
158	                add(key); 
159	            } 
160	        } 
161	    } 
162	     
163	    public int size() { 
164	        return size; 
165	    } 
166	    //Returns true if the key is present, false otherwise 
167	    public boolean contains(String key) { 
168	        if (!isValidKey(key)) { 
169	                throw new IllegalArgumentException("Invalid key"); 
170	        } 
171	 
172	        int index = hash(key); 
173	        for (int i = 0; i < table.length; i++) { 
174	            int probe = (index + i) % table.length; 
175	            String current = table[probe]; 
176	            if (current == EMPTY) { 
177	                return false; 
178	            } 
179	            if (key.equals(current)) { 
180	                return true; 
181	            } 
182	        } 
183	        return false; 
184	    } 
185	    //Returns true if all values are valid, false otherwise 
186	    public boolean containsAll(String[] keys) { 
187	        if (keys == null) { 
188	                return false; 
189	        } 
190	        for (String key : keys) { 
191	            if (!isValidKey(key) || !contains(key)) { 
192	                return false; 
193	            } 
194	        } 
195	        return true; 
196	    } 
197	} 

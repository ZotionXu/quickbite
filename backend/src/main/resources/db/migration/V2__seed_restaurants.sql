INSERT INTO restaurants (name, address, phone, image_url) VALUES
 ('Burger King', '773 N Mathilda Ave, Sunnyvale, CA 94085', '(408) 736-0101', 'https://picsum.photos/seed/bk/400/300'),
 ('Sushi Ota', '15015 NE 24th St, Redmond, WA 98052', '(425) 555-0142', 'https://picsum.photos/seed/sushi/400/300'),
 ('Taco Express', '8020 161st Ave NE, Redmond, WA 98052', '(425) 555-0188', 'https://picsum.photos/seed/taco/400/300'),
 ('Noodle House', '16330 NE 74th St, Redmond, WA 98052', '(425) 555-0123', 'https://picsum.photos/seed/noodle/400/300');

INSERT INTO menu_items (restaurant_id, name, description, price, image_url) VALUES
 (1, 'Whopper', 'Flame-grilled beef burger with lettuce, tomato and onion', 6.39, 'https://picsum.photos/seed/whopper/200'),
 (1, 'Chicken Fries', 'Crispy chicken strips shaped like fries', 4.49, 'https://picsum.photos/seed/cfries/200'),
 (1, 'Onion Rings', 'Golden fried onion rings', 2.99, 'https://picsum.photos/seed/rings/200'),
 (2, 'Salmon Nigiri', 'Two pieces of fresh salmon over rice', 6.50, 'https://picsum.photos/seed/salmon/200'),
 (2, 'Spicy Tuna Roll', 'Tuna, spicy mayo and cucumber', 8.95, 'https://picsum.photos/seed/tuna/200'),
 (2, 'Miso Soup', 'Tofu, seaweed and green onion', 3.00, 'https://picsum.photos/seed/miso/200'),
 (3, 'Carnitas Taco', 'Slow-cooked pork with onion and cilantro', 3.75, 'https://picsum.photos/seed/carnitas/200'),
 (3, 'Chicken Burrito', 'Grilled chicken, rice, beans and salsa', 10.25, 'https://picsum.photos/seed/burrito/200'),
 (3, 'Chips and Guacamole', 'Fresh tortilla chips with house guacamole', 5.50, 'https://picsum.photos/seed/guac/200'),
 (4, 'Beef Noodle Soup', 'Braised beef shank in spicy broth', 14.95, 'https://picsum.photos/seed/beefnoodle/200'),
 (4, 'Dan Dan Noodles', 'Sichuan noodles with pork and chili oil', 12.50, 'https://picsum.photos/seed/dandan/200'),
 (4, 'Pork Dumplings', 'Eight pan-fried dumplings', 9.95, 'https://picsum.photos/seed/dumplings/200');

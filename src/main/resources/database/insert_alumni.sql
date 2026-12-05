INSERT INTO organisations(id,name) SELECT 1,'Google' WHERE NOT EXISTS (SELECT 1 FROM organisations WHERE id=1);
INSERT INTO organisations(id,name) SELECT 2,'Microsoft' WHERE NOT EXISTS (SELECT 1 FROM organisations WHERE id=2);
INSERT INTO organisations(id,name) SELECT 3,'Infosys' WHERE NOT EXISTS (SELECT 1 FROM organisations WHERE id=3);
INSERT INTO organisations(id,name) SELECT 4,'Adobe' WHERE NOT EXISTS (SELECT 1 FROM organisations WHERE id=4);

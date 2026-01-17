# -*- coding: utf-8 -*-
"""
Created on Fri Dec  5 21:09:37 2025

@author: kamatcho
"""

from sklearn import svm
from sklearn.model_selection import train_test_split
from sklearn.metrics import classification_report
from skimage.io import imread
from skimage.transform import resize
import os
import numpy as np

# 1. Charger les images et créer X et y
X = []
y = []

classes = [
    'Tarte de Maçã',
    'Pain au chocolat', 
    'Croissant',
    'Bolo de Arroz',
    'Baguette',
    'Mil Folhas',
    'Bola de berlim',
    'Pastel de nata',
    'Palmier'
]

for label, classe in enumerate(classes):
    folder = f'Pastry/{classe}'
    for filename in os.listdir(folder):
        img_path = os.path.join(folder, filename)

        # ignorer les fichiers non-images
        if not img_path.lower().endswith(('.png', '.jpg', '.jpeg')):
            continue

        try:
            img = imread(img_path, as_gray=True)
        except:
            print("Image ignorée (corrompue) :", img_path)
            continue

        img_resized = resize(img, (64, 64))
        X.append(img_resized.flatten())
        y.append(label)

X = np.array(X)
y = np.array(y)

# 2. Diviser en train/test
X_train, X_test, y_train, y_test = train_test_split(
    X, y, test_size=0.2, random_state=42)

# 3. Entraîner SVM
clf = svm.SVC(probability=True)
clf.fit(X_train, y_train)

# 4. Tester le modèle
y_pred = clf.predict(X_test)
print(classification_report(y_test, y_pred, target_names=classes))

# 5. Test sur une seule image
test_img_path = 'Pastry/test/Croissant_test.jpg'

test_img = imread(test_img_path, as_gray=True)
test_img = resize(test_img, (64, 64)).flatten()

# Probabilités
pred_prob = clf.predict_proba([test_img])[0]

# Trouver la classe avec probabilité max
pred_class = np.argmax(pred_prob)

# Affichage du résultat
print(f'Classe prédite : {classes[pred_class]}')
print("Probabilités :")

for i, c in enumerate(classes):
    print(f"  {c} : {pred_prob[i]*100:.2f}%")

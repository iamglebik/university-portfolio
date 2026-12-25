import numpy as np
import matplotlib.pyplot as plt
import sys
import io

sys.stdout = io.TextIOWrapper(sys.stdout.buffer, encoding='utf-8')

plt.rcParams['font.family'] = 'DejaVu Sans'
plt.rcParams['axes.unicode_minus'] = False

def f(x, y):
    return y/x + x/y

def dfdy(x, y):
    return 1/x - x/(y**2)

def u_exact(x):
    return x * np.sqrt(2*np.log(x) + 1)

def trapezoid_newton(a, b, h, y0, tol=1e-12):
    n = int((b - a) / h)
    x = np.linspace(a, b, n+1)
    y = np.zeros(n+1)
    y[0] = y0
    
    for i in range(n):
        xn = x[i]
        yn = y[i]
        xn1 = x[i+1]
        
        z = yn + h * f(xn, yn)
        
        for _ in range(50):
            F = z - yn - h/2 * f(xn, yn) - h/2 * f(xn1, z)
            dF = 1 - h/2 * dfdy(xn1, z)
            if abs(dF) < 1e-12:
                break
            z_new = z - F / dF
            if abs(z_new - z) < tol:
                z = z_new
                break
            z = z_new
        y[i+1] = z
    return x, y

def runge_kutta_3(a, b, h, y0):
    n = int((b - a) / h)
    x = np.linspace(a, b, n+1)
    y = np.zeros(n+1)
    y[0] = y0
    
    for i in range(n):
        k1 = f(x[i], y[i])
        k2 = f(x[i] + 2/3 * h, y[i] + 2/3 * h * k1)
        k3 = f(x[i] + 2/3 * h, y[i] - 1/3 * h * k1 + h * k2)
        y[i+1] = y[i] + h * (1/4 * k1 + 2/4 * k2 + 1/4 * k3)
    return x, y

def runge_error_estimate(y_h, y_h2, p):
    y_h2_at_h_nodes = y_h2[::2]
    max_diff = np.max(np.abs(y_h - y_h2_at_h_nodes))
    error_estimate = max_diff / (2**p - 1)
    return max_diff, error_estimate

a, b = 1.0, 2.0
y0 = 1.0

h1 = 0.1
h2 = 0.05

print("="*60)
print("ЧИСЛЕННОЕ РЕШЕНИЕ ЗАДАЧИ КОШИ")
print(f"Уравнение: u' = u/x + x/u, x = [{a}, {b}], u({a}) = {y0}")
print("="*60)

print("\n1. НЕЯВНЫЙ МЕТОД ТРАПЕЦИЙ (порядок p = 2)\n")

x1_t, y1_t = trapezoid_newton(a, b, h1, y0)
x2_t, y2_t = trapezoid_newton(a, b, h2, y0)

u1_t = u_exact(x1_t)
u2_t = u_exact(x2_t)

err_t_h = np.max(np.abs(u1_t - y1_t))
err_t_h2 = np.max(np.abs(u2_t - y2_t))
p_t = np.log2(err_t_h / err_t_h2) if err_t_h2 > 0 else 0

print(f"Шаг h = {h1}:")
print(f"  max |u - y_h|     = {err_t_h:.6e}")
print(f"\nШаг h/2 = {h2}:")
print(f"  max |u - y_h/2|   = {err_t_h2:.6e}")
print(f"\nПрактический порядок точности p = {p_t:.3f}")
print(f"Теоретический порядок: 2")
print(f"Отношение погрешностей: {err_t_h/err_t_h2:.3f} (теоретическое: 4)")

print("\n2. ЯВНЫЙ МЕТОД РУНГЕ-КУТТЫ 3-го ПОРЯДКА (p = 3)\n")

x1_rk, y1_rk = runge_kutta_3(a, b, h1, y0)
x2_rk, y2_rk = runge_kutta_3(a, b, h2, y0)

u1_rk = u_exact(x1_rk)
u2_rk = u_exact(x2_rk)

err_rk_h = np.max(np.abs(u1_rk - y1_rk))
err_rk_h2 = np.max(np.abs(u2_rk - y2_rk))
p_rk = np.log2(err_rk_h / err_rk_h2) if err_rk_h2 > 0 else 0

print(f"Шаг h = {h1}:")
print(f"  max |u - y_h|     = {err_rk_h:.6e}")
print(f"\nШаг h/2 = {h2}:")
print(f"  max |u - y_h/2|   = {err_rk_h2:.6e}")
print(f"\nПрактический порядок точности p = {p_rk:.3f}")
print(f"Теоретический порядок: 3")
print(f"Отношение погрешностей: {err_rk_h/err_rk_h2:.3f} (теоретическое: 8)")

print("\n3. СРАВНЕНИЕ МЕТОДОВ (для h/2 = 0.05)")
print(f"Метод трапеций: max погрешность = {err_t_h2:.6e}")
print(f"Метод Рунге-Кутты 3: max погрешность = {err_rk_h2:.6e}")
print(f"РК3 точнее трапеций в {err_t_h2/err_rk_h2:.1f} раз")

print("\n4. ПОГРЕШНОСТИ В УЗЛАХ (трапеции, h/2):")
for i in range(0, len(x2_t), 5):
    print(f"x = {x2_t[i]:.2f}, u={u2_t[i]:.8f}, y={y2_t[i]:.8f}, |u-y|={abs(u2_t[i]-y2_t[i]):.2e}")

print("\n5. ОЦЕНКА ПОГРЕШНОСТИ МЕТОДОМ РУНГЕ")
print("   (оценка приближает погрешность на сетке h/2)\n")

max_diff_t, error_est_t = runge_error_estimate(y1_t, y2_t, p=2)
max_diff_rk, error_est_rk = runge_error_estimate(y1_rk, y2_rk, p=3)

print(f"Метод трапеций (p=2):")
print(f"  max|y^h - y^(h/2)|           = {max_diff_t:.6e}")
print(f"  Оценка погрешности R         = {error_est_t:.6e}")
print(f"  Фактическая погрешность на h/2 = {err_t_h2:.6e}")
print(f"  Отношение (оценка/факт)      = {error_est_t/err_t_h2:.3f}")

print(f"\nМетод Рунге-Кутты 3 (p=3):")
print(f"  max|y^h - y^(h/2)|           = {max_diff_rk:.6e}")
print(f"  Оценка погрешности R         = {error_est_rk:.6e}")
print(f"  Фактическая погрешность на h/2 = {err_rk_h2:.6e}")
print(f"  Отношение (оценка/факт)      = {error_est_rk/err_rk_h2:.3f}")

print("\n6. ВЫВОД ПО ОЦЕНКЕ РУНГЕ:")
print("   Оценка погрешности методом Рунге даёт значение,")
print("   близкое к фактической погрешности на сетке h/2,")
print("   что позволяет использовать её для апостериорной оценки точности.")

plt.figure(figsize=(10, 6))
x_fine = np.linspace(a, b, 1000)
u_fine = u_exact(x_fine)

plt.plot(x_fine, u_fine, 'k-', linewidth=2, label='Точное решение u(x)')
plt.plot(x2_t, y2_t, 'ro', markersize=5, label='y_{h/2} (трапеции)')
plt.plot(x2_rk, y2_rk, 'bs', markersize=4, markerfacecolor='none', label='y_{h/2} (Рунге-Кутта 3)')

plt.xlabel('x', fontsize=12)
plt.ylabel('u(x)', fontsize=12)
plt.title('Сравнение точного и численного решений (h/2 = 0.05)', fontsize=14)
plt.legend(fontsize=11)
plt.grid(True, alpha=0.3)
plt.tight_layout()
plt.savefig('lab4_result.png', dpi=150)
print("\n7. ГРАФИК СОХРАНЕН КАК 'lab4_result.png'")
plt.show()
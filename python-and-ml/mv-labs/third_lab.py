import numpy as np
from scipy.integrate import quad

def f(x):
    is_scalar = np.isscalar(x)
    if is_scalar:
        x = np.array([x])
    else:
        x = np.asarray(x, dtype=float)
    
    result = np.empty_like(x, dtype=float)
    mask = np.abs(x - 1.0) < 1e-15
    result[mask] = 0.5
    result[~mask] = np.log(x[~mask]) / (x[~mask]**2 - 1)
    
    if is_scalar:
        return result[0]
    return result

I_exact, _ = quad(f, 0.1, 1.0, epsabs=1e-14, epsrel=1e-14, limit=500, points=[1.0])

print(f"Точное значение интеграла: {I_exact:.15e}")
print(f"Проверка: {I_exact:.10f}\n")

def composite_trapezoid(f, a, b, N):
    h = (b - a) / N
    x = np.linspace(a, b, N+1)
    fx = f(x)
    return h * (0.5 * fx[0] + np.sum(fx[1:-1]) + 0.5 * fx[-1])

def composite_simpson(f, a, b, N):
    if N % 2 != 0:
        N += 1
    h = (b - a) / N
    x = np.linspace(a, b, N+1)
    fx = f(x)
    return h/3 * (fx[0] + fx[-1]
                  + 4 * np.sum(fx[1:-1:2])
                  + 2 * np.sum(fx[2:-2:2]))

nodes_gauss = np.array([
    -0.9782286581460570, -0.8870625997680953, -0.7301520055740494,
    -0.5190961292068118, -0.26954315595234496, 0.,
    0.26954315595234496, 0.5190961292068118, 0.7301520055740494,
    0.8870625997680953, 0.9782286581460570
])

weights_gauss = np.array([
    0.05566856711617366, 0.1255803694649046, 0.18629021092773426,
    0.23319376459199048, 0.26280454451024665, 0.2729250867779006,
    0.26280454451024665, 0.23319376459199048, 0.18629021092773426,
    0.1255803694649046, 0.05566856711617366
])

def gauss_legendre(f, a, b):
    mid = (a + b) / 2
    half_length = (b - a) / 2
    nodes_scaled = mid + half_length * nodes_gauss
    return half_length * np.sum(weights_gauss * f(nodes_scaled))

eps = 1e-7
a, b = 0.1, 1.0
max_iter = 30

for formula_name, formula_func, p_theor in [
    ("Составная КФ трапеций", composite_trapezoid, 2),
    ("Составная КФ Симпсона", composite_simpson, 4)
]:
    print(f"\n{'='*90}")
    print(f"{formula_name} (теоретический порядок p = {p_theor})")
    print(f"{'='*90}")
    print(f"{'Nk':<12} {'hk':<14} {'Skh':<22} {'Rkh (Рунге)':<16} {'|I - Skh|':<16} {'Практ. пор.'}")
    print("-" * 96)
    
    N = 4
    R_prev = None
    
    for iteration in range(max_iter):
        h = (b - a) / N
        Skh = formula_func(f, a, b, N)
        S2kh = formula_func(f, a, b, N * 2)
        
        R = abs(Skh - S2kh) / (2**p_theor - 1)
        error = abs(I_exact - Skh)
        
        if R_prev is not None and R_prev > 0 and R > 0:
            p_pract = np.log2(R_prev / R)
        else:
            p_pract = float('nan')
        
        print(f"{N:<12} {h:<14.6e} {Skh:<22.15f} {R:<16.8e} {error:<16.8e} {p_pract:<16.2f}")
        
        if R < eps:
            print(f"\n>>> Достигнута точность eps = {eps} при N = {N}")
            break
        
        R_prev = R
        N *= 2
    else:
        print(f"\n>>> Максимальное число итераций ({max_iter}) достигнуто")

print(f"\n{'='*90}")
print("Квадратурная формула Гаусса-Лежандра (k=11)")
print(f"{'='*90}")
S_gauss = gauss_legendre(f, a, b)
print(f"Приближённое значение: {S_gauss:.15e}")
print(f"Точное значение:       {I_exact:.15e}")
print(f"Абсолютная погрешность: {abs(I_exact - S_gauss):.2e}")

print(f"\n{'='*90}")
print("ПРОВЕРКА РЕЗУЛЬТАТОВ")
print(f"{'='*90}")
print(f"Интеграл положительный, т.к. ln(x) < 0 и x^2-1 < 0 на [0.1, 1)")
print(f"Предел в точке x=1: lim(x->1) ln(x)/(x^2-1) = 0.5")
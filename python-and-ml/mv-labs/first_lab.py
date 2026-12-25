import numpy as np
import matplotlib.pyplot as plt
from matplotlib import rcParams

rcParams['font.family'] = 'DejaVu Sans'

a, b = -3, 3

def f1(x):
    return np.sin(x)

def f2(x):
    return np.sqrt(np.abs(x) + 4)

def equidistant_nodes(n):
    """Равноотстоящие узлы на [a, b]"""
    return np.array([a + i * (b - a) / n for i in range(n + 1)])

def chebyshev_nodes(n):
    """Чебышевские узлы на [a, b]"""
    k = np.arange(n + 1)
    return (a + b) / 2 + (b - a) / 2 * np.cos((2 * k + 1) * np.pi / (2 * (n + 1)))

def divided_differences(x_nodes, y_nodes):
    """Вычисление разделённых разностей для многочлена Ньютона"""
    n = len(x_nodes)
    coef = y_nodes.copy()
    for j in range(1, n):
        for i in range(n - 1, j - 1, -1):
            coef[i] = (coef[i] - coef[i - 1]) / (x_nodes[i] - x_nodes[i - j])
    return coef

def newton_polynomial(coef, x_nodes, x):
    """Вычисление многочлена Ньютона по схеме Горнера"""
    n = len(coef) - 1
    result = coef[n]
    for i in range(n - 1, -1, -1):
        result = result * (x - x_nodes[i]) + coef[i]
    return result

def compute_error(x_plot, f, nodes, coef):
    """Вычисление равномерной нормы погрешности"""
    y_true = f(x_plot)
    y_interp = np.array([newton_polynomial(coef, nodes, xi) for xi in x_plot])
    return np.max(np.abs(y_true - y_interp))

def plot_interpolation(f, f_name, n_values, filename_prefix):
    """Построение графиков интерполяции для разных n и типов узлов"""
    fig, axes = plt.subplots(2, 3, figsize=(15, 10))
    axes = axes.flatten()
    
    x_plot = np.linspace(a, b, 501)
    y_true = f(x_plot)
    
    plot_idx = 0
    for i, n in enumerate(n_values):
        for node_type in ['equidistant', 'chebyshev']:
            ax = axes[plot_idx]
            
            if node_type == 'equidistant':
                nodes = equidistant_nodes(n)
                title = f'{f_name}, n={n}, равноотстоящие узлы'
            else:
                nodes = chebyshev_nodes(n)
                title = f'{f_name}, n={n}, чебышевские узлы'
            
            y_nodes = f(nodes)
            coef = divided_differences(nodes, y_nodes)
            
            y_interp = np.array([newton_polynomial(coef, nodes, xi) for xi in x_plot])
            
            ax.plot(x_plot, y_true, 'k-', label='f(x)', linewidth=2)
            ax.plot(x_plot, y_interp, 'r--', label=f'P_{n}(x)', linewidth=2)
            ax.plot(nodes, y_nodes, 'bo', label='узлы', markersize=4)
            
            ax.set_xlabel('x')
            ax.set_ylabel('y')
            ax.set_title(title)
            ax.legend()
            ax.grid(True, alpha=0.3)
            
            plot_idx += 1
    
    plt.tight_layout()
    plt.savefig(f'{filename_prefix}_interpolation.png', dpi=150, bbox_inches='tight')
    plt.show()

def plot_convergence(f, f_name, filename):
    """Построение графиков сходимости"""
    n_range = np.arange(1, 62, 5)
    x_plot = np.linspace(a, b, 501)
    
    errors_eq = []
    errors_cheb = []
    
    for n in n_range:
        nodes_eq = equidistant_nodes(n)
        coef_eq = divided_differences(nodes_eq, f(nodes_eq))
        errors_eq.append(compute_error(x_plot, f, nodes_eq, coef_eq))
        
        nodes_cheb = chebyshev_nodes(n)
        coef_cheb = divided_differences(nodes_cheb, f(nodes_cheb))
        errors_cheb.append(compute_error(x_plot, f, nodes_cheb, coef_cheb))
    
    plt.figure(figsize=(10, 6))
    plt.semilogy(n_range, errors_eq, 'b-o', label='Равноотстоящие узлы', linewidth=2)
    plt.semilogy(n_range, errors_cheb, 'r-s', label='Чебышевские узлы', linewidth=2)
    
    plt.xlabel('Степень многочлена n')
    plt.ylabel('Равномерная норма погрешности ||r_n||')
    plt.title(f'Сходимость интерполяционного процесса для {f_name}')
    plt.legend()
    plt.grid(True, alpha=0.3)
    
    plt.savefig(filename, dpi=150, bbox_inches='tight')
    plt.show()

def save_points_to_file(f, n, node_type, filename):
    """Сохранение точек для построения графиков в сторонних программах"""
    nodes = equidistant_nodes(n) if node_type == 'equidistant' else chebyshev_nodes(n)
    coef = divided_differences(nodes, f(nodes))
    
    x_plot = np.array([a + i * (b - a) / 500 for i in range(501)])
    y_plot = np.array([newton_polynomial(coef, nodes, xi) for xi in x_plot])
    
    data = np.column_stack((x_plot, y_plot))
    np.savetxt(filename, data, header='x P(x)', comments='', fmt='%.6f')

def main():
    print("Интерполяционный многочлен Ньютона")
    print(f"Вариант 9: f1(x) = sin x, f2(x) = sqrt(|x|+4), отрезок [{a}, {b}]")
    
    print("\nПостроение графиков для f1(x) = sin x...")
    plot_interpolation(f1, 'f1(x) = sin x', [2, 10, 20], 'f1')
    
    print("Построение графиков для f2(x) = sqrt(|x|+4)...")
    plot_interpolation(f2, 'f2(x) = √(|x|+4)', [2, 10, 20], 'f2')
    
    print("\nПостроение графиков сходимости...")
    plot_convergence(f1, 'f1(x) = sin x', 'convergence_f1.png')
    plot_convergence(f2, 'f2(x) = √(|x|+4)', 'convergence_f2.png')
    
    print("\nСохранение точек в файлы...")
    save_points_to_file(f1, 10, 'chebyshev', 'f1_cheb_n10.txt')
    save_points_to_file(f2, 10, 'equidistant', 'f2_eq_n10.txt')
    
    print("\nПрограмма завершена. Графики сохранены в текущую директорию.")

if __name__ == "__main__":
    main()
#include "simulation.h"
#include <cmath>
#include <algorithm>

Simulation::Simulation(int width, int height, QObject *parent)
    : QObject(parent), width(width), height(height), phase(0.0f), glowPhase(0.0f)
{
    data.resize(width * height, 0.0f);
}

void Simulation::calculate(const QPointF& s1, const QPointF& s2,
                           float wavelength1, float wavelength2)
{
    float k1 = 2.0f * M_PI / wavelength1;
    float k2 = 2.0f * M_PI / wavelength2;

    float maxVal = 0.0f;

    for (int y = 0; y < height; ++y) {
        for (int x = 0; x < width; ++x) {
            float dx1 = x - s1.x();
            float dy1 = y - s1.y();
            float dx2 = x - s2.x();
            float dy2 = y - s2.y();

            float r1 = std::sqrt(dx1*dx1 + dy1*dy1);
            float r2 = std::sqrt(dx2*dx2 + dy2*dy2);

            float val = std::sin(k1 * r1 + phase) + std::sin(k2 * r2 + phase);
            val = val * val;

            data[y * width + x] = val;
            if (val > maxVal) maxVal = val;
        }
    }

    if (maxVal > 0) {
        for (auto& val : data) {
            val /= maxVal;
        }
    }

    emit dataUpdated();
}

QImage Simulation::getImage(int filter) const
{
    QImage image(width, height, QImage::Format_RGB32);

    for (int y = 0; y < height; ++y) {
        for (int x = 0; x < width; ++x) {
            float val = data[y * width + x];
            int r, g, b;

            if (filter == 0) {
                r = static_cast<int>(val * 255);
                g = static_cast<int>((1 - val) * 200);
                b = static_cast<int>(val * 128 + (1 - val) * 64);
            } else if (filter == 1) {
                r = static_cast<int>((1 - val) * 180 + val * 75);
                g = static_cast<int>(val * 220);
                b = static_cast<int>((1 - val) * 100 + val * 200);
            } else {
                r = static_cast<int>(val * 200 + (1 - val) * 55);
                g = static_cast<int>((1 - val) * 150 + val * 100);
                b = static_cast<int>(val * 255);
            }

            image.setPixel(x, y, qRgb(r, g, b));
        }
    }

    return image;
}

void Simulation::updatePhase(float delta)
{
    phase += delta;
    if (phase > 2.0f * M_PI) {
        phase -= 2.0f * M_PI;
    }
}

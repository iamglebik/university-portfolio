#ifndef SIMULATION_H
#define SIMULATION_H

#include <QObject>
#include <QVector>
#include <QPointF>
#include <QImage>

class Simulation : public QObject
{
    Q_OBJECT
public:
    explicit Simulation(int width = 200, int height = 200, QObject *parent = nullptr);

    void calculate(const QPointF& s1, const QPointF& s2,
                   float wavelength1, float wavelength2);

    const QVector<float>& getData() const { return data; }
    int getWidth() const { return width; }
    int getHeight() const { return height; }
    QImage getImage(int filter) const;

    void updatePhase(float delta);
    float getPhase() const { return phase; }
    float getGlowPhase() const { return glowPhase; }
    void updateGlowPhase(float delta) { glowPhase += delta; }

signals:
    void dataUpdated();

private:
    int width;
    int height;
    QVector<float> data;
    float phase;
    float glowPhase;
};

#endif

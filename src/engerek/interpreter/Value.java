package engerek.interpreter;

public class Value {
    public enum Type {
        INTEGER,
        FLOAT,
        STRING
    }

    private final Type type;
    private final Object value;

    public Value(int value) {
        this.type = Type.INTEGER;
        this.value = value;
    }

    public Value(double value) {
        this.type = Type.FLOAT;
        this.value = value;
    }

    public Value(String value) {
        this.type = Type.STRING;
        this.value = value;
    }

    public Type getType() {
        return type;
    }

    public Object getValue() {
        return value;
    }

    public int asInt() {
        if (type == Type.INTEGER) {
            return (int) value;
        } else if (type == Type.FLOAT) {
            return ((Double) value).intValue();
        } else {
            throw new RuntimeException("Hata: Metin tipi sayıya dönüştürülemez");
        }
    }

    public double asFloat() {
        if (type == Type.INTEGER) {
            return ((Integer) value).doubleValue();
        } else if (type == Type.FLOAT) {
            return (double) value;
        } else {
            throw new RuntimeException("Hata: Metin tipi ondalık sayıya dönüştürülemez");
        }
    }

    public String asString() {
        return value.toString();
    }

    public Value add(Value other) {
        if (this.type == Type.STRING || other.type == Type.STRING) {
            return new Value(this.asString() + other.asString());
        } else if (this.type == Type.FLOAT || other.type == Type.FLOAT) {
            return new Value(this.asFloat() + other.asFloat());
        } else {
            return new Value(this.asInt() + other.asInt());
        }
    }

    public Value subtract(Value other) {
        if (this.type == Type.STRING || other.type == Type.STRING) {
            throw new RuntimeException("Hata: Metinlerle çıkarma işlemi yapılamaz");
        } else if (this.type == Type.FLOAT || other.type == Type.FLOAT) {
            return new Value(this.asFloat() - other.asFloat());
        } else {
            return new Value(this.asInt() - other.asInt());
        }
    }

    public Value multiply(Value other) {
        if (this.type == Type.STRING || other.type == Type.STRING) {
            throw new RuntimeException("Hata: Metinlerle çarpma işlemi yapılamaz");
        } else if (this.type == Type.FLOAT || other.type == Type.FLOAT) {
            return new Value(this.asFloat() * other.asFloat());
        } else {
            return new Value(this.asInt() * other.asInt());
        }
    }

    public Value divide(Value other) {
        if (this.type == Type.STRING || other.type == Type.STRING) {
            throw new RuntimeException("Hata: Metinlerle bölme işlemi yapılamaz");
        }

        double div = other.asFloat();
        if (div == 0) {
            throw new RuntimeException("Hata: Sıfıra bölme hatası");
        }

        if (this.type == Type.FLOAT || other.type == Type.FLOAT) {
            return new Value(this.asFloat() / div);
        } else {
            return new Value(this.asInt() / other.asInt());
        }
    }

    public Value modulo(Value other) {
        if (this.type == Type.STRING || other.type == Type.STRING) {
            throw new RuntimeException("Hata: Metinlerle mod işlemi yapılamaz");
        }

        double div = other.asFloat();
        if (div == 0) {
            throw new RuntimeException("Hata: Sıfıra bölme hatası");
        }

        if (this.type == Type.FLOAT || other.type == Type.FLOAT) {
            return new Value(this.asFloat() % other.asFloat());
        } else {
            return new Value(this.asInt() % other.asInt());
        }
    }

    public int compare(Value other) {
        if (this.type == Type.STRING && other.type == Type.STRING) {
            return this.asString().compareTo(other.asString());
        } else if (this.type == Type.STRING || other.type == Type.STRING) {
            throw new RuntimeException("Hata: Metin ve sayı karşılaştırılamaz");
        } else {
            double v1 = this.asFloat();
            double v2 = other.asFloat();
            return Double.compare(v1, v2);
        }
    }

    @Override
    public String toString() {
        return asString();
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj)
            return true;
        if (obj == null || getClass() != obj.getClass())
            return false;
        Value other = (Value) obj;

        if (this.type == Type.STRING && other.type == Type.STRING) {
            return this.value.equals(other.value);
        } else if (this.type == Type.STRING || other.type == Type.STRING) {
            return false;
        } else {
            // Numeric comparison
            return Double.compare(this.asFloat(), other.asFloat()) == 0;
        }
    }
}

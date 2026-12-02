package hu.rushhour.io;

import hu.rushhour.logic.Board;
import hu.rushhour.logic.Level;
import hu.rushhour.model.Hero;
import hu.rushhour.model.Orientation;
import hu.rushhour.model.Position;
import hu.rushhour.model.Side;
import hu.rushhour.model.Vehicle;
import java.io.IOException;
import java.nio.file.Path;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.transform.OutputKeys;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerException;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;
import org.xml.sax.SAXException;

/** Optional feature: saves / restores the running game as an XML file. */
public class XmlGameStateStore {

    public void save(Path path, Level level, String playerName) throws IOException {
        try {
            Document doc = DocumentBuilderFactory.newInstance().newDocumentBuilder().newDocument();
            Element root = doc.createElement("game");
            doc.appendChild(root);
            root.setAttribute("player", playerName);
            root.setAttribute("rows", String.valueOf(level.board().getRows()));
            root.setAttribute("cols", String.valueOf(level.board().getCols()));
            root.appendChild(heroElement(doc, "human", level.human()));
            root.appendChild(heroElement(doc, "computer", level.computer()));
            for (Vehicle v : level.board().getVehicles()) {
                Element e = doc.createElement("vehicle");
                e.setAttribute("id", String.valueOf(v.id()));
                e.setAttribute("orientation", v.orientation().name());
                e.setAttribute("length", String.valueOf(v.length()));
                e.setAttribute("origin", v.origin().toString());
                root.appendChild(e);
            }
            Transformer transformer = TransformerFactory.newInstance().newTransformer();
            transformer.setOutputProperty(OutputKeys.INDENT, "yes");
            transformer.transform(new DOMSource(doc), new StreamResult(path.toFile()));
        } catch (ParserConfigurationException | TransformerException e) {
            throw new IOException("Cannot write XML: " + e.getMessage(), e);
        }
    }

    public SavedGame load(Path path) throws IOException, LevelFormatException {
        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true); //NOSONAR: feature name, not network URL
            Document doc = factory.newDocumentBuilder().parse(path.toFile());
            Element root = doc.getDocumentElement();
            Board board = new Board(Integer.parseInt(root.getAttribute("rows")),
                    Integer.parseInt(root.getAttribute("cols")));
            NodeList list = root.getElementsByTagName("vehicle");
            for (int i = 0; i < list.getLength(); i++) {
                Element e = (Element) list.item(i);
                board.addVehicle(new Vehicle(LevelTextStore.singleChar(e.getAttribute("id")),
                        Orientation.valueOf(e.getAttribute("orientation")),
                        Integer.parseInt(e.getAttribute("length")),
                        Position.parse(e.getAttribute("origin"))));
            }
            Level level = new Level(board, readHero(root, "human"), readHero(root, "computer"));
            return new SavedGame(level, root.getAttribute("player"));
        } catch (ParserConfigurationException | SAXException e) {
            throw new LevelFormatException("Invalid XML file: " + e.getMessage(), e);
        } catch (IllegalArgumentException e) {
            throw new LevelFormatException("Invalid game data: " + e.getMessage(), e);
        }
    }

    private static Element heroElement(Document doc, String tag, Hero hero) {
        Element e = doc.createElement(tag);
        e.setAttribute("id", String.valueOf(hero.vehicleId()));
        e.setAttribute("exit", hero.exit().name());
        return e;
    }

    private static Hero readHero(Element root, String tag) {
        Element e = (Element) root.getElementsByTagName(tag).item(0);
        if (e == null) {
            throw new IllegalArgumentException("Missing <" + tag + "> element");
        }
        return new Hero(LevelTextStore.singleChar(e.getAttribute("id")), Side.valueOf(e.getAttribute("exit")));
    }
}
